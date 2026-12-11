package ru.university.equiprent.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.api.UserApi;
import ru.university.equiprent.dto.UserDto;
import ru.university.equiprent.dto.UserResponse;
import ru.university.equiprent.service.UserService;

@RequiredArgsConstructor
@RestController
public class UserController implements UserApi {
    private final UserService userService;

    public List<UserResponse> getAll() {
        return userService.getUsers().stream().map(UserResponse::from).toList();
    }

    public UserResponse get(Long id) {
        return UserResponse.from(userService.getUser(id));
    }

    public UserResponse create(UserDto request) {
        return UserResponse.from(userService.create(request));
    }

    public UserResponse update(Long id, UserDto request) {
        return UserResponse.from(userService.updateUser(id, request));
    }

    public ResponseEntity<Void> delete(Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
