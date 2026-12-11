package ru.university.equiprent.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import ru.university.equiprent.model.Sensor;
import ru.university.equiprent.model.SensorType;

public interface SensorRepository extends JpaRepository<Sensor, Long> {
    // Последнее показание датчика заданного типа
    Optional<Sensor> findTopByBusIdAndTypeOrderByTimestampDesc(Long busId, SensorType type);

    List<Sensor> findByBusIdAndTypeOrderByTimestampAsc(Long busId, SensorType type);

    Page<Sensor> findByBusId(Long busId, Pageable pageable);

    Page<Sensor> findByBusIdAndType(Long busId, SensorType type, Pageable pageable);

    Page<Sensor> findByType(SensorType type, Pageable pageable);

    // Для графиков и отчётов за период
    List<Sensor> findByBusIdAndTypeAndTimestampBetweenOrderByTimestampAsc(Long busId, SensorType type,
            LocalDateTime from, LocalDateTime to);
}
