package ru.university.equiprent.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.dto.EquipmentRequest;
import ru.university.equiprent.dto.EquipmentResponse;
import ru.university.equiprent.model.Equipment;
import ru.university.equiprent.model.EquipmentCategory;
import ru.university.equiprent.model.EquipmentStatus;
import ru.university.equiprent.repository.EquipmentCategoryRepository;
import ru.university.equiprent.repository.EquipmentRepository;
import ru.university.equiprent.repository.spec.EquipmentSpecifications;
import ru.university.equiprent.storage.StorageService;

@Service
@RequiredArgsConstructor
public class EquipmentService {
    private final EquipmentRepository repository;
    private final EquipmentCategoryRepository categoryRepository;
    private final StorageService storageService;
    @Transactional(readOnly = true)
    public Page<EquipmentResponse> search(
            Long categoryId,
            EquipmentStatus status,
            String title, Pageable pageable) {
        return repository.findAll(EquipmentSpecifications.withFilter(
                categoryId, status, title), pageable)
                .map(this::toResponse);
    }

    @Cacheable(cacheNames = "equipmentCatalog", key = "'available'")
    @Transactional(readOnly = true)
    public List<EquipmentResponse> findAllAvailable() {
        return repository.findAll(EquipmentSpecifications.withFilter(
                null, EquipmentStatus.AVAILABLE, null)).stream()
                .map(this::toResponse).toList();
    }

    public EquipmentResponse findById(Long id) {
        return toResponse(repository.findById(id).orElseThrow(() -> new RuntimeException("Equipment not found ")));
    }

    @CacheEvict(cacheNames = "equipmentCatalog", allEntries = true)
    public EquipmentResponse create(EquipmentRequest request) {

        EquipmentCategory category = categoryRepository
                .findById(request.categoryId()).orElseThrow(() -> new RuntimeException("Category not found "));

        Equipment equipment = Equipment.builder()
                .title(request.title()).category(category)
                .serialNumber(request.serialNumber())
                .dailyRate(request.dailyRate())
                .build();

        return toResponse(repository.save(equipment));

    }

    @CacheEvict(cacheNames = "equipmentCatalog", allEntries = true)
    public EquipmentResponse update(EquipmentRequest request, Long id) {
        Equipment equipment = repository.findById(id).orElseThrow(
                () -> new RuntimeException("Equipment not found "));
        equipment.setTitle(request.title());
        equipment.setDailyRate(request.dailyRate());
        equipment.setId(id);
        return toResponse(repository.save(equipment));

    }

    @CacheEvict(cacheNames = "equipmentCatalog", allEntries = true)
    public void delete(Long id) {
        Equipment equipment = repository.findById(id).orElseThrow(() -> new RuntimeException("Equipment not found "));
        repository.delete(equipment);

    }

    @Transactional 
    @CacheEvict(cacheNames = "equipmentCatalog", allEntries = true)
    public String uploadPhoto(Long id, MultipartFile file){
        Equipment equipment = repository.findById(id).orElseThrow(() -> new RuntimeException("Equipment not found "));
        String url = storageService.store("equipment-photos", file);
        equipment.setPhotoUrl(url);
        return url;
    }

    private EquipmentResponse toResponse(Equipment equipment) {
        return new EquipmentResponse(equipment.getId(),
                equipment.getTitle(),
                equipment.getDailyRate(),
                equipment.getStatus(),
                equipment.getCategory().getName(),
                equipment.getSerialNumber());
    }
}
