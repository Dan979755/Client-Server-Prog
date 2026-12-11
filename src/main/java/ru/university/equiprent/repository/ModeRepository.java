package ru.university.equiprent.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.university.equiprent.model.Mode;
import ru.university.equiprent.model.ModeType;

public interface ModeRepository extends JpaRepository<Mode, Long> {
    Optional<Mode> findByModeType(ModeType modeType);
}
