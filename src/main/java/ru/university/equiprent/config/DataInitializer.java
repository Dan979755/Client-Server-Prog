package ru.university.equiprent.config;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.model.Permission;
import ru.university.equiprent.model.Role;
import ru.university.equiprent.model.User;
import ru.university.equiprent.repository.PermissionRepository;
import ru.university.equiprent.repository.RoleRepository;
import ru.university.equiprent.repository.UserRepository;

/**
 * Начальные права, роли и пользователи.
 * Работает и на пустой, и на уже заполненной БД: недостающее досоздаётся, существующее не трогается.
 *
 * Роли:
 * ADMIN     — всё;
 * MANAGER   — диспетчер: автобусы, режимы, показания, управление салоном, отчёты;
 * USER      — водитель: просмотр и ручное управление салоном;
 * MODERATOR — только просмотр;
 * DEVICE    — IoT-датчик: только отправка показаний.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Profile("!test")
public class DataInitializer implements ApplicationRunner {
    private static final List<String> RESOURCES = List.of("bus", "sensor", "mode", "cabin", "user", "role",
            "permission", "report");
    private static final List<String> OPERATIONS = List.of("read", "write", "delete");

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final PermissionRepository permissionRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        createPermissionsIfNotExists();
        createRolesIfNotExists();
        createUsersIfNotExists();
    }

    private void createPermissionsIfNotExists() {
        for (String resource : RESOURCES) {
            for (String operation : OPERATIONS) {
                ensurePermission(resource, operation);
            }
        }
    }

    private void createRolesIfNotExists() {
        Role admin = ensureRole("ADMIN");
        permissionRepository.findAll().forEach(permission -> admin.getPermissions().add(permission));
        roleRepository.save(admin);

        grant(ensureRole("MANAGER"),
                "bus:read", "bus:write",
                "mode:read", "mode:write",
                "sensor:read", "sensor:write", "sensor:delete",
                "cabin:read", "cabin:write",
                "report:read", "user:read");
        grant(ensureRole("USER"),
                "bus:read", "mode:read", "sensor:read", "cabin:read", "cabin:write", "report:read");
        grant(ensureRole("MODERATOR"),
                "bus:read", "mode:read", "sensor:read", "cabin:read", "report:read",
                "user:read", "role:read", "permission:read");
        grant(ensureRole("DEVICE"), "sensor:write");
    }

    private void createUsersIfNotExists() {
        Map<String, String> users = Map.of(
                "admin", "ADMIN",
                "manager", "MANAGER",
                "user", "USER",
                "device", "DEVICE");
        users.forEach((username, roleTitle) -> {
            if (userRepository.findByUsername(username).isPresent()) {
                return;
            }
            Role role = roleRepository.findByTitle(roleTitle).orElseThrow();
            userRepository.save(User.builder()
                    .username(username)
                    .password(passwordEncoder.encode(username))
                    .roles(Set.of(role))
                    .build());
            log.info("Создан пользователь {} с ролью {}", username, roleTitle);
        });
    }

    private Permission ensurePermission(String resource, String operation) {
        return permissionRepository.findByPermissionAndOperation(resource, operation)
                .orElseGet(() -> {
                    log.info("Создано право {}:{}", resource, operation);
                    return permissionRepository.save(
                            Permission.builder().permission(resource).operation(operation).build());
                });
    }

    private Role ensureRole(String title) {
        return roleRepository.findByTitle(title)
                .orElseGet(() -> roleRepository.save(Role.builder().title(title).build()));
    }

    private void grant(Role role, String... permissions) {
        for (String value : permissions) {
            String[] parts = value.split(":");
            role.getPermissions().add(ensurePermission(parts[0], parts[1]));
        }
        roleRepository.save(role);
    }
}
