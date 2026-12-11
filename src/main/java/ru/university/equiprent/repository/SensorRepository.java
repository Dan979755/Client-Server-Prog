package ru.university.equiprent.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.university.equiprent.model.Sensor;
import ru.university.equiprent.model.SensorType;

public interface SensorRepository extends JpaRepository<Sensor, Long> {
    // Последнее показание датчика заданного типа
    Optional<Sensor> findTopByBusIdAndTypeOrderByTimestampDesc(Long busId, SensorType type);

    List<Sensor> findByBusIdAndTypeOrderByTimestampAsc(Long busId, SensorType type);
}
