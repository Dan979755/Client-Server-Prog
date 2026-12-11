package ru.university.equiprent.report;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.model.Equipment;
import ru.university.equiprent.model.EquipmentCategory;
import ru.university.equiprent.repository.EquipmentCategoryRepository;
import ru.university.equiprent.repository.EquipmentRepository;

@Component
@RequiredArgsConstructor
public class EquipmentRowImporter {
    private final EquipmentRepository repository;
    private final EquipmentCategoryRepository categoryRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void importRow(String title, String categoryName, String serialNumber, BigDecimal dailyRate) {
        EquipmentCategory category = categoryRepository.findByName(categoryName).orElseGet(
                () -> categoryRepository.save(
                        EquipmentCategory.builder().name(categoryName).build()));
        repository.save(Equipment.builder()
                .title(title).category(category)
                .serialNumber(serialNumber).dailyRate(dailyRate)
                .build());
    }
}
