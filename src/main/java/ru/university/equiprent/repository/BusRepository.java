package ru.university.equiprent.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.university.equiprent.model.Bus;

public interface BusRepository extends JpaRepository<Bus, Long> {
    // Сколько автобусов используют режим (нельзя удалить используемый режим)
    long countByModeId(Long modeId);
}
