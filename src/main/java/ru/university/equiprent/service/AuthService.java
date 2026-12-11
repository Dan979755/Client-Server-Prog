package ru.university.equiprent.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.LoginRequest;
import ru.university.equiprent.dto.LoginResponse;
import ru.university.equiprent.dto.UserLoggedDto;
import ru.university.equiprent.jwt.JwtTokenProviderImpl;
import ru.university.equiprent.mapper.UserMapper;
import ru.university.equiprent.model.Role;
import ru.university.equiprent.model.Token;
import ru.university.equiprent.model.User;
import ru.university.equiprent.repository.TokenRepository;
import ru.university.equiprent.repository.UserRepository;
import ru.university.equiprent.util.CookieUtil;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

        @Value("${app.jwt.access_token.duration.minute}")
        private long accessTokenDurationMinute;

        @Value("${app.jwt.access_token.duration.second}")
        private long accessTokenDurationSecond;

        @Value("${app.jwt.refresh_token.duration.day}")
        private long refreshTokenDurationDay;

        @Value("${app.jwt.refresh_token.duration.second}")
        private long refreshTokenDurationSecond;

        private final UserRepository userRepository;
        private final TokenRepository tokenRepository;
        private final JwtTokenProviderImpl tokenProvider;
        private final CookieUtil cookieUtil;
        private final AuthenticationManager authenticationManager;

        @Transactional
        public ResponseEntity<LoginResponse> login(LoginRequest loginRequest, String accessToken, String refreshToken) {
                String username = loginRequest.username();
                log.info("Попытка входа в систему для пользователя: {}", username);
                log.trace("Входящие токены при входе для {}: accessTokenPresent={}, refreshTokenPresent={}",
                                username, accessToken != null, refreshToken != null);

                Authentication authentication;
                try {
                        authentication = authenticationManager.authenticate(
                                        new UsernamePasswordAuthenticationToken(username, loginRequest.password()));
                } catch (AuthenticationException e) {
                        log.warn("Неудачная попытка входа для пользователя '{}': {}", username, e.getMessage());
                        throw e;
                }

                User user = userRepository.findByUsername(username).orElseThrow(() -> {
                        log.error("Пользователь '{}' прошел аутентификацию, но не найден в БД", username);
                        return new RuntimeException("User not found");
                });

                boolean accessTokenValid = tokenProvider.validateToken(accessToken);
                boolean refreshTokenValid = tokenProvider.validateToken(refreshToken);
                log.debug("Статус существующих токенов пользователя {}: accessValid={}, refreshValid={}",
                                username, accessTokenValid, refreshTokenValid);

                HttpHeaders responseHeaders = new HttpHeaders();
                Token newAccessToken;
                Token newRefreshToken;

                revokeAllTokenOfUser(user);

                Set<String> roleNames = user.getRoles().stream()
                                .map(Role::getAuthority)
                                .collect(Collectors.toSet());
                log.trace("Роли пользователя {}: {}", username, roleNames);

                if (!accessTokenValid && !refreshTokenValid) {
                        log.debug("Оба токена недействительны или отсутствуют. Генерация новой пары токенов для {}",
                                        username);
                        newAccessToken = tokenProvider.generateAccessToken(
                                        Map.of("roles", roleNames),
                                        accessTokenDurationMinute, ChronoUnit.MINUTES, user);
                        newRefreshToken = tokenProvider.generateRefreshToken(
                                        refreshTokenDurationDay, ChronoUnit.DAYS, user);

                        newAccessToken.setUser(user);
                        newRefreshToken.setUser(user);

                        tokenRepository.saveAll(List.of(newAccessToken, newRefreshToken));
                        addAccessTokenCookie(responseHeaders, newAccessToken);
                        addRefreshTokenCookie(responseHeaders, newRefreshToken);
                }

                if (!accessTokenValid && refreshTokenValid) {
                        log.debug("Access-токен недействителен, Refresh-токен валиден. Обновление только Access-токена для {}",
                                        username);
                        newAccessToken = tokenProvider.generateAccessToken(
                                        Map.of("roles", roleNames),
                                        accessTokenDurationMinute, ChronoUnit.MINUTES, user);
                        addAccessTokenCookie(responseHeaders, newAccessToken);
                }

                if (accessTokenValid && refreshTokenValid) {
                        log.debug("Оба токена валидны при повторном входе. Перевыпуск новой пары токенов для {}",
                                        username);
                        newAccessToken = tokenProvider.generateAccessToken(
                                        Map.of("roles", roleNames),
                                        accessTokenDurationMinute, ChronoUnit.MINUTES, user);
                        newRefreshToken = tokenProvider.generateRefreshToken(
                                        refreshTokenDurationDay, ChronoUnit.DAYS, user);

                        newAccessToken.setUser(user);
                        newRefreshToken.setUser(user);

                        tokenRepository.saveAll(List.of(newAccessToken, newRefreshToken));
                        addAccessTokenCookie(responseHeaders, newAccessToken);
                        addRefreshTokenCookie(responseHeaders, newRefreshToken);
                }

                SecurityContextHolder.getContext().setAuthentication(authentication);

                String displayRoles = roleNames.toString();
                LoginResponse loginResponse = new LoginResponse(true, displayRoles);

                log.info("Пользователь '{}' успешно вошел в систему с ролями: {}", username, displayRoles);
                return ResponseEntity.ok().headers(responseHeaders).body(loginResponse);
        }

        @Transactional
        public ResponseEntity<LoginResponse> refresh(String refreshToken) {
                log.debug("Запрос на обновление Access-токена");
                log.trace("Переданный refreshToken присутствует: {}", refreshToken != null);

                boolean refreshTokenValid = tokenProvider.validateToken(refreshToken);
                if (!refreshTokenValid) {
                        log.warn("Попытка обновления токена с недействительным или просроченным refresh-токеном");
                        throw new RuntimeException("Refresh token is invalid");
                }

                String username = tokenProvider.getUsernameFromToken(refreshToken);
                log.debug("Refresh-токен валиден для пользователя: {}", username);

                User user = userRepository.findByUsername(username).orElseThrow(() -> {
                        log.error("Пользователь '{}' из валидного refresh-токена не найден в БД", username);
                        return new RuntimeException("User not found");
                });

                Set<String> roleNames = user.getRoles().stream()
                                .map(Role::getAuthority)
                                .collect(Collectors.toSet());

                Token newAccessToken = tokenProvider.generateAccessToken(
                                Map.of("roles", roleNames),
                                accessTokenDurationMinute, ChronoUnit.MINUTES, user);

                HttpHeaders responseHeaders = new HttpHeaders();
                addAccessTokenCookie(responseHeaders, newAccessToken);

                String displayRoles = roleNames.toString();
                LoginResponse loginResponse = new LoginResponse(true, displayRoles);

                log.info("Access-токен успешно обновлен для пользователя: {}", username);
                return ResponseEntity.ok().headers(responseHeaders).body(loginResponse);
        }

        @Transactional
        public ResponseEntity<LoginResponse> logout(String accessToken, String refreshToken) {
                log.debug("Запрос на выход из системы (logout)");
                SecurityContextHolder.clearContext();

                String username;
                try {
                        username = tokenProvider.getUsernameFromToken(accessToken);
                } catch (Exception e) {
                        log.error("Ошибка при извлечении имени пользователя из access-токена во время выхода: {}",
                                        e.getMessage(), e);
                        throw e;
                }

                log.info("Выход из системы для пользователя: {}", username);

                User user = userRepository.findByUsername(username).orElseThrow(() -> {
                        log.error("Пользователь '{}' не найден в БД при попытке выхода", username);
                        return new RuntimeException("User not found");
                });

                revokeAllTokenOfUser(user);

                HttpHeaders responseHeaders = new HttpHeaders();
                responseHeaders.add(HttpHeaders.SET_COOKIE, cookieUtil.deleteAccessTokenCookie().toString());
                responseHeaders.add(HttpHeaders.SET_COOKIE, cookieUtil.deleteRefreshTokenCookie().toString());
                log.trace("Заголовки удаления cookie добавлены для пользователя: {}", username);

                LoginResponse loginResponse = new LoginResponse(false, "Logged out successfully");
                log.info("Пользователь '{}' успешно вышел из системы", username);
                return ResponseEntity.ok().headers(responseHeaders).body(loginResponse);
        }

        @Transactional
        public UserLoggedDto getUserLoggedInfo() {
                log.trace("Запрос информации о текущем аутентифицированном пользователе");
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

                if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
                        log.warn("Попытка получить информацию о пользователе без аутентификации (Anonymous)");
                        throw new RuntimeException("No user authenticated");
                }
                String username = authentication.getName();
                log.debug("Получение профиля для текущего пользователя: {}", username);
                User user = userRepository.findByUsername(username).orElseThrow(() -> {
                        log.error("Аутентифицированный пользователь '{}' не найден в БД", username);
                        return new RuntimeException("User not found");
                });
                return UserMapper.userToUserLoggedDto(user);
        }

        private void addAccessTokenCookie(HttpHeaders httpHeaders, Token token) {
                log.trace("Установка cookie для Access-токена (срок действия: {} сек)", accessTokenDurationSecond);
                httpHeaders.add(HttpHeaders.SET_COOKIE,
                                cookieUtil.createAccessTokenCookie(token.getValue(), accessTokenDurationSecond)
                                                .toString());
        }

        private void addRefreshTokenCookie(HttpHeaders httpHeaders, Token token) {
                log.trace("Установка cookie для Refresh-токена (срок действия: {} сек)", refreshTokenDurationSecond);
                httpHeaders.add(HttpHeaders.SET_COOKIE,
                                cookieUtil.createRefreshTokenCookie(token.getValue(), refreshTokenDurationSecond)
                                                .toString());
        }

        private void revokeAllTokenOfUser(User user) {
                // get all user tokens
                Set<Token> tokens = user.getTokens();
                log.debug("Отзыв всех активных токенов для пользователя '{}' (всего токенов в БД: {})",
                                user.getUsername(), tokens.size());
                tokens.forEach(token -> {
                        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
                                log.trace("Удаление просроченного токена ID={} пользователя '{}'", token.getId(),
                                                user.getUsername());
                                tokenRepository.delete(token);
                        } else if (!token.isDisabled()) {
                                log.trace("Деактивация активного токена ID={} пользователя '{}'", token.getId(),
                                                user.getUsername());
                                token.setDisabled(true);
                                tokenRepository.save(token);
                        }
                });
        }
}