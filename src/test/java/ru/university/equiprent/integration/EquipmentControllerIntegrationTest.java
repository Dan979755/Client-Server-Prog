package ru.university.equiprent.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import ru.university.equiprent.controller.EquipmentController;
import ru.university.equiprent.dto.CsvImportResult;
import ru.university.equiprent.dto.EquipmentRequest;
import ru.university.equiprent.dto.EquipmentResponse;
import ru.university.equiprent.jwt.JwtAuthFilter;
import ru.university.equiprent.model.EquipmentStatus;
import ru.university.equiprent.report.EquipmentImportService;
import ru.university.equiprent.service.EquipmentService;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(controllers = EquipmentController.class, excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthFilter.class))
@WithMockUser(username = "admin", authorities = { "equipment:read", "equipment:write", "equipment:delete" })
class EquipmentControllerIntegrationTest {

        private static final String BASE_URL = "/api/equipment";

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockitoBean
        private EquipmentService service;

        @MockitoBean
        private EquipmentImportService importService;

        @MockitoBean
        private CacheManager cacheManager;

        @Test
        @DisplayName("POST /api/equipment: должен вернуть 200 OK при валидном запросе")
        void create_WhenValidRequest_ShouldReturn200() throws Exception {
                EquipmentRequest request = new EquipmentRequest(
                                "Бетономешалка",
                                new BigDecimal("1200.00"),
                                1L,
                                "SN-777");
                EquipmentResponse response = new EquipmentResponse(
                                10L,
                                "Бетономешалка",
                                new BigDecimal("1200.00"),
                                EquipmentStatus.AVAILABLE,
                                "Строительное оборудование",
                                "SN-777");

                when(service.create(any(EquipmentRequest.class))).thenReturn(response);

                mockMvc.perform(post(BASE_URL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(10L))
                                .andExpect(jsonPath("$.title").value("Бетономешалка"))
                                .andExpect(jsonPath("$.dailyRate").value(1200.00))
                                .andExpect(jsonPath("$.serialNumber").value("SN-777"));
        }

        @Test
        @DisplayName("POST /api/equipment: должен вернуть 400 Bad Request при невалидных полях")
        void create_WhenInvalidRequest_ShouldReturn400() throws Exception {
                EquipmentRequest invalidRequest = new EquipmentRequest(
                                "   ",
                                new BigDecimal("-10.00"),
                                null,
                                null);

                mockMvc.perform(post(BASE_URL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(invalidRequest)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status").value(400));

                verifyNoInteractions(service);
        }

        @Test
        @DisplayName("GET /api/equipment: должен корректно парсить параметры фильтрации и пагинации")
        void getAll_ShouldPassFiltersToService() throws Exception {
                EquipmentResponse item = new EquipmentResponse(
                                1L, "Дрель", new BigDecimal("300.00"),
                                EquipmentStatus.AVAILABLE, "Инструмент", "SN-1");
                when(service.search(eq(2L), eq(EquipmentStatus.AVAILABLE), eq("Дрель"), any(Pageable.class)))
                                .thenReturn(new PageImpl<>(List.of(item)));

                mockMvc.perform(get(BASE_URL)
                                .param("categoryId", "2")
                                .param("status", "AVAILABLE")
                                .param("title", "Дрель")
                                .param("page", "0")
                                .param("size", "5"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.content[0].title").value("Дрель"));
        }

        @Test
        @DisplayName("GET /api/equipment/available: должен возвращать список доступного оборудования")
        void getAllAvailable_ShouldReturnList() throws Exception {
                EquipmentResponse item = new EquipmentResponse(
                                1L, "Дрель", new BigDecimal("300.00"),
                                EquipmentStatus.AVAILABLE, "Инструмент", "SN-1");
                when(service.findAllAvailable()).thenReturn(List.of(item));

                mockMvc.perform(get(BASE_URL + "/available"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].id").value(1L));
        }

        @Test
        @DisplayName("PUT /api/equipment: должен обновлять оборудование (id передается как query-параметр)")
        void update_ShouldReturnUpdatedEquipment() throws Exception {
                EquipmentRequest request = new EquipmentRequest(
                                "Перфоратор",
                                new BigDecimal("600.00"),
                                1L,
                                "SN-222");
                EquipmentResponse response = new EquipmentResponse(
                                10L,
                                "Перфоратор",
                                new BigDecimal("600.00"),
                                EquipmentStatus.AVAILABLE,
                                "Инструмент",
                                "SN-222");

                when(service.update(any(EquipmentRequest.class), eq(10L))).thenReturn(response);

                mockMvc.perform(put(BASE_URL)
                                .param("id", "10")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(10L))
                                .andExpect(jsonPath("$.title").value("Перфоратор"));
        }

        @Test
        @DisplayName("POST /api/equipment/{id}/photo: должен принимать MultipartFile")
        void uploadPhoto_ShouldReturnUrl() throws Exception {
                MockMultipartFile file = new MockMultipartFile(
                                "file",
                                "drill.jpg",
                                MediaType.IMAGE_JPEG_VALUE,
                                "fake-image-content".getBytes());

                when(service.uploadPhoto(eq(10L), any())).thenReturn("https://cdn.site");

                mockMvc.perform(multipart(BASE_URL + "/{id}/photo", 10L)
                                .file(file))
                                .andExpect(status().isOk())
                                .andExpect(content().string("https://cdn.site"));
        }

        @Test
        @DisplayName("POST /api/equipment/import: должен принимать CSV файл и возвращать CsvImportResult")
        void importCsv_ShouldReturnImportResult() throws Exception {
                MockMultipartFile file = new MockMultipartFile(
                                "file",
                                "equipment.csv",
                                "text/csv",
                                "title,serialNumber\nDrill,SN-1".getBytes());
                CsvImportResult importResult = mock(CsvImportResult.class);
                when(importService.importCsv(any(InputStream.class))).thenReturn(importResult);

                mockMvc.perform(multipart(BASE_URL + "/import")
                                .file(file))
                                .andExpect(status().isOk());

                verify(importService).importCsv(any(InputStream.class));
        }

        @Test
        @DisplayName("DELETE /api/equipment: должен вернуть 204 No Content (id передается как query-параметр)")
        void delete_ShouldReturn204() throws Exception {
                doNothing().when(service).delete(10L);

                mockMvc.perform(delete(BASE_URL)
                                .param("id", "10"))
                                .andExpect(status().isNoContent());
        }
}
