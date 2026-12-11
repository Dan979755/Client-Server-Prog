package ru.university.equiprent.repository.spec;

import org.springframework.data.jpa.domain.Specification;

import ru.university.equiprent.model.Equipment;
import ru.university.equiprent.model.EquipmentStatus;

public class EquipmentSpecifications {
    public static Specification<Equipment> withFilter(
            Long categoryId,
            EquipmentStatus status,
            String title) {
        return Specification.allOf(
                categoryIdEquals(categoryId),
                statusEquals(status),
                titleContains(title));

    }

    private static Specification<Equipment> categoryIdEquals(Long categoryId) {

        return (root, query, cb) -> {
            if (categoryId == null)
                return null;
            return cb.equal(root.get("category").get("id"), categoryId);
        };
    }

    private static Specification<Equipment> statusEquals(EquipmentStatus status) {

        return (root, query, cb) -> {
            if (status == null)
                return null;
            return cb.equal(root.get("status"), status);
        };

    }

    private static Specification<Equipment> titleContains(String title) {

        return (root, query, cb) -> {
            if (title == null || title.isBlank() || title.trim().isEmpty())
                return null;
            return cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%");
        };

    }
}
