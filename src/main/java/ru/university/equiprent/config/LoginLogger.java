package ru.university.equiprent.config;

import org.springframework.context.ApplicationListener;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class LoginLogger implements ApplicationListener<AuthenticationSuccessEvent> {
    public static final String ANSI_PURPLE = "\u001B[35m";
    public static final String ANSI_RESET = "\u001B[0m";

    @Override
    public void onApplicationEvent(@NonNull AuthenticationSuccessEvent event) {
        String userName = event.getAuthentication().getName();
        log.info("{} User [{}] logged successfully {}", ANSI_PURPLE, userName, ANSI_RESET);
    }

}
