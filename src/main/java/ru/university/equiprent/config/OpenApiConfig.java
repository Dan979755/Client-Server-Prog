package ru.university.equiprent.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

// Заголовок и описание документации Swagger UI
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI smartBusOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Умный автобус — API")
                .version("1.0")
                .description("Управление микроклиматом, освещением и музыкой в салоне по данным IoT-датчиков. "
                        + "Сначала выполните POST /api/auth/login — токен сохранится в HttpOnly-cookie."));
    }
}
