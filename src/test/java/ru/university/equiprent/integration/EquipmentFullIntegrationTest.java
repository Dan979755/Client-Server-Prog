package ru.university.equiprent.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import ru.university.equiprent.dto.EquipmentRequest;
import ru.university.equiprent.dto.EquipmentResponse;
import ru.university.equiprent.model.Equipment;
import ru.university.equiprent.model.EquipmentCategory;
import ru.university.equiprent.model.EquipmentStatus;
import ru.university.equiprent.repository.EquipmentCategoryRepository;
import ru.university.equiprent.repository.EquipmentRepository;
import ru.university.equiprent.storage.StorageService;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@WithMockUser(username = "admin", authorities = {
        "EQUIPMENT:READ",
        "EQUIPMENT:WRITE",
        "EQUIPMENT:DELETE"
})
class EquipmentFullIntegrationTest {

    private static final String BASE_URL = "/api/equipment";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private EquipmentCategoryRepository categoryRepository;

    @Autowired
    private CacheManager cacheManager;

    @MockitoBean
    private StorageService storageService;

    private EquipmentCategory savedCategory;

    @BeforeEach
    void setUp() {
        equipmentRepository.deleteAll();
        categoryRepository.deleteAll();

        if (cacheManager.getCache("equipmentCatalog") != null) {
            Objects.requireNonNull(cacheManager.getCache("equipmentCatalog")).clear();
        }

        EquipmentCategory category = new EquipmentCategory();
        category.setName("Генераторы");
        savedCategory = categoryRepository.save(category);
    }

    private RequestPostProcessor adminUser() {
        return user("admin").authorities(
                new SimpleGrantedAuthority("EQUIPMENT:READ"),
                new SimpleGrantedAuthority("EQUIPMENT:WRITE"),
                new SimpleGrantedAuthority("EQUIPMENT:DELETE"));
    }

    @Test
    @DisplayName("Полный цикл: создание -> поиск по спецификации -> обновление -> удаление")
    void fullCrudAndSpecificationFlow() throws Exception {
        // 1. Создание оборудования
        EquipmentRequest createRequest = new EquipmentRequest(
                "Генератор Honda EU22i",
                new BigDecimal("1500.00"),
                savedCategory.getId(),
                "HONDA-001");

        String responseJson = mockMvc.perform(post(BASE_URL)
                .with(adminUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Генератор Honda EU22i"))
                .andExpect(jsonPath("$.categoryName").value("Генераторы"))
                .andReturn().getResponse().getContentAsString();

        EquipmentResponse created = objectMapper.readValue(responseJson, EquipmentResponse.class);
        assertThat(equipmentRepository.existsBySerialNumber("HONDA-001")).isTrue();

        // 2. Поиск через EquipmentSpecifications
        mockMvc.perform(get(BASE_URL)
                .with(adminUser())
                .param("categoryId", savedCategory.getId().toString())
                .param("status", "AVAILABLE")
                .param("title", "Honda"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].serialNumber").value("HONDA-001"));

        // 3. Обновление оборудования (id как query-параметр согласно EquipmentApi)
        EquipmentRequest updateRequest = new EquipmentRequest(
                "Генератор Honda EU22i (Обновленный)",
                new BigDecimal("1800.00"),
                savedCategory.getId(),
                "HONDA-001");

        mockMvc.perform(put(BASE_URL)
                .with(adminUser())
                .param("id", created.id().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Генератор Honda EU22i (Обновленный)"))
                .andExpect(jsonPath("$.dailyRate").value(1800.00));

        // 4. Загрузка фото
        MockMultipartFile photo = new MockMultipartFile(
                "file", "honda.png", MediaType.IMAGE_PNG_VALUE, "img".getBytes());
        when(storageService.store(eq("equipment-photos"), any())).thenReturn("https://s3/honda.png");

        mockMvc.perform(multipart(BASE_URL + "/{id}/photo", created.id())
                .file(photo)
                .with(adminUser()))
                .andExpect(status().isOk())
                .andExpect(content().string("https://s3/honda.png"));

        Equipment inDb = equipmentRepository.findById(created.id()).orElseThrow();
        assertThat(inDb.getPhotoUrl()).isEqualTo("https://s3/honda.png");

        // 5. Удаление оборудования (id как query-параметр согласно EquipmentApi)
        mockMvc.perform(delete(BASE_URL)
                .with(adminUser())
                .param("id", created.id().toString()))
                .andExpect(status().isNoContent());

        assertThat(equipmentRepository.findById(created.id())).isEmpty();
    }

    @Test
    @DisplayName("Кэширование: findAllAvailable должен кэшироваться и сбрасываться при создании")
    void caching_ShouldCacheAvailableAndEvictOnCreate() throws Exception {
        equipmentRepository.save(Equipment.builder()
                .title("Доступный генератор")
                .category(savedCategory)
                .serialNumber("SN-AVAIL-1")
                .dailyRate(new BigDecimal("1000.00"))
                .status(EquipmentStatus.AVAILABLE)
                .build());

        mockMvc.perform(get(BASE_URL + "/available").with(adminUser()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        assertThat(cacheManager.getCache("equipmentCatalog")).isNotNull();
        assertThat(cacheManager.getCache("equipmentCatalog").get("available")).isNotNull();

        EquipmentRequest secondRequest = new EquipmentRequest(
                "Второй генератор",
                new BigDecimal("1100.00"),
                savedCategory.getId(),
                "SN-AVAIL-2");

        mockMvc.perform(post(BASE_URL)
                .with(adminUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(secondRequest)))
                .andExpect(status().isOk());

        mockMvc.perform(get(BASE_URL + "/available").with(adminUser()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
