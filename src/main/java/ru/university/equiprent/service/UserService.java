package ru.university.equiprent.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.UserDto;
import ru.university.equiprent.exception.DuplicateResourceException;
import ru.university.equiprent.exception.InvalidRequestException;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.mapper.UserMapper;
import ru.university.equiprent.model.Role;
import ru.university.equiprent.model.User;
import ru.university.equiprent.repository.RoleRepository;
import ru.university.equiprent.repository.TokenRepository;
import ru.university.equiprent.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenRepository tokenRepository;

    @Transactional(readOnly = true)
    public List<UserDto> getUsers() {
        return userRepository.findAll().stream()
                .map(UserMapper::userToUserDto).toList();
    }

    @Transactional
    public UserDto create(UserDto userDto) {
        if (userRepository.findByUsername(userDto.username()).isPresent()) {
            throw new DuplicateResourceException("Пользователь " + userDto.username() + " уже существует");
        }
        if (userDto.password() == null || userDto.password().length() < 4) {
            throw new InvalidRequestException("Пароль обязателен, минимум 4 символа");
        }
        User user = UserMapper.userDtoToUser(userDto);
        user.setRoles(findRoles(userDto.role()));
        user.setPassword(passwordEncoder.encode(userDto.password()));
        User saved = userRepository.save(user);
        log.info("Создан пользователь {} с ролями {}", saved.getUsername(), userDto.role());
        return UserMapper.userToUserDto(saved);
    }

    @Transactional(readOnly = true)
    public UserDto getUser(Long userId) {
        return UserMapper.userToUserDto(getEntity(userId));
    }

    @Transactional(readOnly = true)
    public UserDto getUser(String username) {
        User user = userRepository.findByUsername(username).orElseThrow(
                () -> new ResourceNotFoundException("Пользователь " + username + " не найден"));
        return UserMapper.userToUserDto(user);
    }

    @Transactional
    public UserDto updateUser(Long userId, UserDto userDto) {
        User user = getEntity(userId);
        userRepository.findByUsername(userDto.username())
                .filter(other -> !other.getId().equals(userId))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Логин " + userDto.username() + " уже занят");
                });
        user.setUsername(userDto.username());
        // пароль меняется, только если передан
        if (userDto.password() != null && !userDto.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(userDto.password()));
        }
        user.setRoles(findRoles(userDto.role()));
        log.info("Обновлён пользователь ID={} ({})", userId, user.getUsername());
        return UserMapper.userToUserDto(userRepository.save(user));
    }

    @Transactional
    public String deleteUser(Long userId) {
        User user = getEntity(userId);
        tokenRepository.deleteByUser(user);
        userRepository.delete(user);
        log.info("Удалён пользователь ID={} ({})", userId, user.getUsername());
        return String.format("User with %d deleted successfully", userId);
    }

    private User getEntity(Long userId) {
        return userRepository.findById(userId).orElseThrow(
                () -> new ResourceNotFoundException("Пользователь с ID " + userId + " не найден"));
    }

    // Находим все роли, перечисленные в UserDto
    private Set<Role> findRoles(Set<String> titles) {
        Set<Role> roles = new HashSet<>();
        if (titles != null) {
            for (String roleTitle : titles) {
                Role role = roleRepository.findByTitle(roleTitle.trim().toUpperCase()).orElseThrow(
                        () -> new ResourceNotFoundException("Роль не найдена: " + roleTitle));
                roles.add(role);
            }
        }
        return roles;
    }
}
