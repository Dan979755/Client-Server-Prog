package ru.university.equiprent.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.university.equiprent.model.Token;
import ru.university.equiprent.model.TokenType;
import ru.university.equiprent.model.User;

public interface TokenRepository extends JpaRepository<Token, Long> {
    void deleteByUser(User user);

    // value хранит SHA-256 хэш refresh-токена
    Optional<Token> findByValueAndType(String value, TokenType type);
}
