package ru.university.equiprent.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.university.equiprent.model.ActuatorType;
import ru.university.equiprent.model.ManualOverride;

public interface ManualOverrideRepository extends JpaRepository<ManualOverride, Long> {
    List<ManualOverride> findByBusId(Long busId);

    Optional<ManualOverride> findByBusIdAndActuator(Long busId, ActuatorType actuator);
}
