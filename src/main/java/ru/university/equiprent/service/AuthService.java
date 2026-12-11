package ru.university.equiprent.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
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
import ru.university.equiprent.exception.InvalidTokenException;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.jwt.JwtTokenProviderImpl;
import ru.university.equiprent.mapper.UserMapper;
import ru.university.equiprent.model.Role;
import ru.university.equiprent.model.Token;
import ru.university.equiprent.model.TokenType;
import ru.university.equiprent.model.User;
import ru.university.equiprent.repository.TokenRepository;
import ru.university.equiprent.repository.UserRepository;
import ru.university.equiprent.util.CookieUtil;
import ru.university.equiprent.util.TokenHashUtil;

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

        /**
         * Вход: всегда выдаётся новая пара токенов.
         * Access-токен на сервере не хранится (только в HttpOnly-cookie у клиента),
         * refresh-токен сохраняется в БД только как SHA-256 хэш.
         */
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
                        return new ResourceNotFoundException("Пользователь " + username + " не найден");
                });

                // старые refresh-токены пользователя больше не действуют
                revokeAllTokenOfUser(user);

                Set<String> roleNames = user.getRoles().stream()
                                .map(Role::getAuthority)
                                .collect(Collectors.toSet());
                log.trace("Роли пользователя {}: {}", username, roleNames);

                Token newAccessToken = tokenProvider.generateAccessToken(
                                Map.of("roles", roleNames),
                                accessTokenDurationMinute, ChronoUnit.MINUTES, user);
                Token newRefreshToken = tokenProvider.generateRefreshToken(
                                refreshTokenDurationDay, ChronoUnit.DAYS, user);
                saveRefreshTokenHash(newRefreshToken, user);

                HttpHeaders responseHeaders = new HttpHeaders();
                addAccessTokenCookie(responseHeaders, newAccessToken);
                addRefreshTokenCookie(responseHeaders, newRefreshToken);

                SecurityContextHolder.getContext().setAuthentication(authentication);

                String displayRoles = roleNames.toString();
                LoginResponse loginResponse = new LoginResponse(true, displayRoles);

                log.info("Пользователь '{}' успешно вошел в систему с ролями: {}", username, displayRoles);
                return ResponseEntity.ok().headers(responseHeaders).body(loginResponse);
        }

        /**
         * Новый access-токен по refresh-токену.
         * Refresh должен быть валидным JWT и его хэш должен быть в БД (не отозван и не просрочен).
         */
        @Transactional
        public ResponseEntity<LoginResponse> refresh(String refreshToken) {
                log.debug("Запрос на обновление Access-токена");

                if (!tokenProvider.validateToken(refreshToken)) {
                        log.warn("Попытка обновления токена с недействительным или просроченным refresh-токеном");
                        throw new InvalidTokenException("Refresh-токен недействителен");
                }

                Token stored = tokenRepository.findByValueAndType(TokenHashUtil.sha256(refreshToken), TokenType.REFRESH)
                                .orElseThrow(() -> {
                                        log.warn("Refresh-токен не найден в БД (возможно, уже отозван)");
                                        return new InvalidTokenException("Refresh-токен отозван, выполните вход заново");
                                });
                if (stored.isDisabled() || stored.getExpiryDate().isBefore(LocalDateTime.now())) {
                        log.warn("Refresh-токен ID={} отозван или просрочен", stored.getId());
                        throw new InvalidTokenException("Refresh-токен отозван, выполните вход заново");
                }

                User user = stored.getUser();
                String username = user.getUsername();
                log.debug("Refresh-токен валиден для пользователя: {}", username);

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

                // имя пользователя берём из access-токена, а если он истёк — из refresh-токена
                String token = tokenProvider.validateToken(accessToken) ? accessToken : refreshToken;
                if (!tokenProvider.validateToken(token)) {
                        log.warn("Выход без действующих токенов — просто удаляем cookie");
                        return clearCookies(new LoginResponse(false, "Logged out"));
                }
                String username = tokenProvider.getUsernameFromToken(token);
                log.info("Выход из системы для пользователя: {}", username);

                userRepository.findByUsername(username).ifPresent(this::revokeAllTokenOfUser);

                log.info("Пользователь '{}' успешно вышел из системы", username);
                return clearCookies(new LoginResponse(false, "Logged out successfully"));
        }

        @Transactional
        public UserLoggedDto getUserLoggedInfo() {
                log.trace("Запрос информации о текущем аутентифицированном пользователе");
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

                if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
                        log.warn("Попытка получить информацию о пользователе без аутентификации (Anonymous)");
                        throw new InvalidTokenException("Пользователь не аутентифицирован");
                }
                String username = authentication.getName();
                log.debug("Получение профиля для текущего пользователя: {}", username);
                User user = userRepository.findByUsername(username).orElseThrow(() -> {
                        log.error("Аутентифицированный пользователь '{}' не найден в БД", username);
                        return new ResourceNotFoundException("Пользователь " + username + " не найден");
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

        private ResponseEntity<LoginResponse> clearCookies(LoginResponse body) {
                HttpHeaders responseHeaders = new HttpHeaders();
                responseHeaders.add(HttpHeaders.SET_COOKIE, cookieUtil.deleteAccessTokenCookie().toString());
                responseHeaders.add(HttpHeaders.SET_COOKIE, cookieUtil.deleteRefreshTokenCookie().toString());
                return ResponseEntity.ok().headers(responseHeaders).body(body);
        }

        // В БД попадает только хэш refresh-токена, сам токен уходит клиенту в cookie
        private void saveRefreshTokenHash(Token refreshToken, User user) {
                Token stored = new Token(TokenType.REFRESH, TokenHashUtil.sha256(refreshToken.getValue()),
                                refreshToken.getExpiryDate(), false, user);
                tokenRepository.save(stored);
                log.trace("Сохранён хэш refresh-токена для пользователя '{}'", user.getUsername());
        }

        private void revokeAllTokenOfUser(User user) {
                // get all user tokens
                Set<Token> tokens = user.getTokens() != null ? user.getTokens() : Set.of();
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