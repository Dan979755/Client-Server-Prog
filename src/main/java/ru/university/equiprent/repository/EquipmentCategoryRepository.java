package ru.university.equiprent.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.university.equiprent.model.EquipmentCategory;

public interface EquipmentCategoryRepository extends
        JpaRepository<EquipmentCategory, Long> {
    Optional<EquipmentCategory> findByName(String name);
}
