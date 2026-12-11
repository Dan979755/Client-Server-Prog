package ru.university.equiprent.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import ru.university.equiprent.dto.EquipmentRequest;
import ru.university.equiprent.dto.EquipmentResponse;
import ru.university.equiprent.model.Equipment;
import ru.university.equiprent.model.EquipmentCategory;
import ru.university.equiprent.model.EquipmentStatus;
import ru.university.equiprent.repository.EquipmentCategoryRepository;
import ru.university.equiprent.repository.EquipmentRepository;
import ru.university.equiprent.storage.StorageService;

@ExtendWith(MockitoExtension.class)
public class EquipmentServiceTest {

    @Mock
    private EquipmentRepository repository;

    @Mock
    private EquipmentCategoryRepository categoryRepository;

    @Mock
    private StorageService storageService;

    @InjectMocks
    private EquipmentService service;

    private EquipmentCategory category;
    private Equipment equipment;
    private EquipmentRequest request;

    @BeforeEach
    void setUp() {
        category = new EquipmentCategory();
        category.setId(1L);
        category.setName("Электроинструмент");

        equipment = Equipment.builder()
                .id(10L)
                .title("Перфоратор Bosch")
                .category(category)
                .serialNumber("SN-12345")
                .dailyRate(new BigDecimal("500.00"))
                .status(EquipmentStatus.AVAILABLE)
                .build();

        // Предполагается, что EquipmentRequest — это record(String title, Long
        // categoryId, String serialNumber, BigDecimal dailyRate)
        request = new EquipmentRequest(
                "Перфоратор Bosch",
                new BigDecimal("500.00"),
                category.getId(),
                "SN-12345");
    }

    @Test
    @DisplayName("search: должен возвращать страницу с отфильтрованным оборудованием")
    void search_ShouldReturnPageOfEquipmentResponse() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Equipment> equipmentPage = new PageImpl<>(List.of(equipment), pageable, 1);

        when(repository.findAll(ArgumentMatchers.<Specification<Equipment>>any(), eq(pageable)))
                .thenReturn(equipmentPage);

        Page<EquipmentResponse> result = service.search(1L, EquipmentStatus.AVAILABLE, "Перфоратор", pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        EquipmentResponse response = result.getContent().get(0);
        assertEquals(equipment.getId(), response.id());
        assertEquals(equipment.getTitle(), response.title());
        assertEquals(equipment.getDailyRate(), response.dailyRate());
        assertEquals(equipment.getStatus(), response.status());
        assertEquals(category.getName(), response.categoryName());
        assertEquals(equipment.getSerialNumber(), response.serialNumber());

        verify(repository).findAll(ArgumentMatchers.<Specification<Equipment>>any(), eq(pageable));
    }

    @Test
    @DisplayName("findAllAvailable: должен возвращать список доступного оборудования")
    void findAllAvailable_ShouldReturnListOfAvailableEquipment() {
        when(repository.findAll(ArgumentMatchers.<Specification<Equipment>>any()))
                .thenReturn(List.of(equipment));

        List<EquipmentResponse> result = service.findAllAvailable();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(equipment.getId(), result.get(0).id());
        assertEquals(EquipmentStatus.AVAILABLE, result.get(0).status());

        verify(repository).findAll(ArgumentMatchers.<Specification<Equipment>>any());
    }

    @Test
    @DisplayName("findById: должен возвращать DTO оборудования, если оно найдено")
    void findById_WhenExists_ShouldReturnEquipmentResponse() {
        when(repository.findById(10L)).thenReturn(Optional.of(equipment));

        EquipmentResponse result = service.findById(10L);

        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals("Перфоратор Bosch", result.title());
        assertEquals("Электроинструмент", result.categoryName());
        verify(repository).findById(10L);
    }

    @Test
    @DisplayName("findById: должен выбрасывать RuntimeException, если оборудование не найдено")
    void findById_WhenNotExists_ShouldThrowException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.findById(99L));
        assertEquals("Equipment not found ", exception.getMessage());
        verify(repository).findById(99L);
    }

    @Test
    @DisplayName("create: должен создавать и сохранять оборудование при валидной категории")
    void create_WhenCategoryExists_ShouldSaveAndReturnResponse() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(repository.save(any(Equipment.class))).thenReturn(equipment);

        EquipmentResponse result = service.create(request);

        assertNotNull(result);
        assertEquals(equipment.getId(), result.id());
        assertEquals(request.title(), result.title());
        assertEquals(category.getName(), result.categoryName());

        ArgumentCaptor<Equipment> equipmentCaptor = ArgumentCaptor.forClass(Equipment.class);
        verify(repository).save(equipmentCaptor.capture());

        Equipment savedEntity = equipmentCaptor.getValue();
        assertEquals(request.title(), savedEntity.getTitle());
        assertEquals(category, savedEntity.getCategory());
        assertEquals(request.serialNumber(), savedEntity.getSerialNumber());
        assertEquals(request.dailyRate(), savedEntity.getDailyRate());
        assertEquals(EquipmentStatus.AVAILABLE, savedEntity.getStatus());
    }

    @Test
    @DisplayName("create: должен выбрасывать RuntimeException, если категория не найдена")
    void create_WhenCategoryNotExists_ShouldThrowException() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.create(request));
        assertEquals("Category not found ", exception.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update: должен обновлять поля оборудования, если оно найдено")
    void update_WhenExists_ShouldUpdateAndReturnResponse() {
        EquipmentRequest updateRequest = new EquipmentRequest(
                "Новый Перфоратор",
                new BigDecimal("750.00"),
                category.getId(),
                "SN-99999");

        when(repository.findById(10L)).thenReturn(Optional.of(equipment));
        when(repository.save(any(Equipment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EquipmentResponse result = service.update(updateRequest, 10L);

        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals("Новый Перфоратор", result.title());
        assertEquals(new BigDecimal("750.00"), result.dailyRate());
        verify(repository).save(equipment);
    }

    @Test
    @DisplayName("update: должен выбрасывать RuntimeException, если оборудование не найдено")
    void update_WhenNotExists_ShouldThrowException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.update(request, 99L));
        assertEquals("Equipment not found ", exception.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("delete: должен удалять оборудование, если оно найдено")
    void delete_WhenExists_ShouldDeleteEquipment() {
        when(repository.findById(10L)).thenReturn(Optional.of(equipment));

        service.delete(10L);

        verify(repository).delete(equipment);
    }

    @Test
    @DisplayName("delete: должен выбрасывать RuntimeException, если оборудование не найдено")
    void delete_WhenNotExists_ShouldThrowException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.delete(99L));
        assertEquals("Equipment not found ", exception.getMessage());
        verify(repository, never()).delete(any(Equipment.class));
    }

    @Test
    @DisplayName("uploadPhoto: должен сохранять файл в StorageService и обновлять photoUrl")
    void uploadPhoto_WhenExists_ShouldStorePhotoAndUpdateUrl() {
        MultipartFile file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", "image-bytes".getBytes());
        String expectedUrl = "https://example.com";

        when(repository.findById(10L)).thenReturn(Optional.of(equipment));
        when(storageService.store("equipment-photos", file)).thenReturn(expectedUrl);

        String actualUrl = service.uploadPhoto(10L, file);

        assertEquals(expectedUrl, actualUrl);
        assertEquals(expectedUrl, equipment.getPhotoUrl());
        verify(storageService).store("equipment-photos", file);
    }

    @Test
    @DisplayName("uploadPhoto: должен выбрасывать RuntimeException, если оборудование не найдено")
    void uploadPhoto_WhenNotExists_ShouldThrowException() {
        MultipartFile file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", "image-bytes".getBytes());
        when(repository.findById(99L)).thenReturn(Optional.empty());
        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.uploadPhoto(99L, file));
        assertEquals("Equipment not found ", exception.getMessage());
        verify(storageService, never()).store(any(), any());
    }

}
