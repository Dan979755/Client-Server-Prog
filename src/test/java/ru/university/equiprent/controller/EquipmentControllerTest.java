package ru.university.equiprent.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import ru.university.equiprent.dto.CsvImportResult;
import ru.university.equiprent.dto.EquipmentRequest;
import ru.university.equiprent.dto.EquipmentResponse;
import ru.university.equiprent.model.EquipmentStatus;
import ru.university.equiprent.report.EquipmentImportService;
import ru.university.equiprent.service.EquipmentService;

@ExtendWith(MockitoExtension.class)
class EquipmentControllerTest {

    @Mock
    private EquipmentService service;

    @Mock
    private EquipmentImportService importService;

    @InjectMocks
    private EquipmentController controller;

    private EquipmentResponse sampleResponse;
    private EquipmentRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleResponse = new EquipmentResponse(
                10L,
                "Перфоратор Bosch",
                new BigDecimal("500.00"),
                EquipmentStatus.AVAILABLE,
                "Электроинструмент",
                "SN-12345"
        );

        // Правильный порядок: title, dailyRate, categoryId, serialNumber
        sampleRequest = new EquipmentRequest(
                "Перфоратор Bosch",
                new BigDecimal("500.00"),
                1L,
                "SN-12345"
        );
    }
    @Test
    @DisplayName("getAll: должен вызывать service.search и возвращать страницу")
    void getAll_ShouldReturnPageFromService() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<EquipmentResponse> expectedPage = new PageImpl<>(List.of(sampleResponse));

        when(service.search(1L, EquipmentStatus.AVAILABLE, "Bosch", pageable)).thenReturn(expectedPage);

        Page<EquipmentResponse> result = controller.getAll(1L, EquipmentStatus.AVAILABLE, "Bosch", pageable);

        assertEquals(expectedPage, result);
        verify(service).search(1L, EquipmentStatus.AVAILABLE, "Bosch", pageable);
    }

    @Test
    @DisplayName("get: должен вызывать service.findById и возвращать объект")
    void get_ShouldReturnEquipmentById() {
        when(service.findById(10L)).thenReturn(sampleResponse);

        EquipmentResponse result = controller.get(10L);

        assertEquals(sampleResponse, result);
        verify(service).findById(10L);
    }

    @Test
    @DisplayName("getAllAvailable: должен вызывать service.findAllAvailable и возвращать список")
    void getAllAvailable_ShouldReturnAvailableList() {
        List<EquipmentResponse> expectedList = List.of(sampleResponse);
        when(service.findAllAvailable()).thenReturn(expectedList);

        List<EquipmentResponse> result = controller.getAllAvailable();

        assertEquals(expectedList, result);
        verify(service).findAllAvailable();
    }

    @Test
    @DisplayName("create: должен вызывать service.create и возвращать созданный объект")
    void create_ShouldReturnCreatedEquipment() {
        when(service.create(sampleRequest)).thenReturn(sampleResponse);

        EquipmentResponse result = controller.create(sampleRequest);

        assertEquals(sampleResponse, result);
        verify(service).create(sampleRequest);
    }

    @Test
    @DisplayName("update: должен вызывать service.update и возвращать обновленный объект")
    void update_ShouldReturnUpdatedEquipment() {
        when(service.update(sampleRequest, 10L)).thenReturn(sampleResponse);

        EquipmentResponse result = controller.update(sampleRequest, 10L);

        assertEquals(sampleResponse, result);
        verify(service).update(sampleRequest, 10L);
    }

    @Test
    @DisplayName("uploadPhoto: должен вызывать service.uploadPhoto и возвращать URL")
    void uploadPhoto_ShouldReturnPhotoUrl() {
        MultipartFile file = new MockMultipartFile("file", "test.png", "image/png", new byte[]{1, 2, 3});
        String expectedUrl = "http://cdn.local/test.png";

        when(service.uploadPhoto(10L, file)).thenReturn(expectedUrl);

        String result = controller.uploadPhoto(10L, file);

        assertEquals(expectedUrl, result);
        verify(service).uploadPhoto(10L, file);
    }

    @Test
    @DisplayName("importCsv: должен передавать InputStream в importService и возвращать результат")
    void importCsv_WhenValidFile_ShouldReturnImportResult() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        InputStream inputStream = new ByteArrayInputStream("title,serial\nDrill,SN1".getBytes());
        CsvImportResult expectedResult = mock(CsvImportResult.class);

        when(file.getInputStream()).thenReturn(inputStream);
        when(importService.importCsv(inputStream)).thenReturn(expectedResult);

        CsvImportResult result = controller.importCsv(file);

        assertEquals(expectedResult, result);
        verify(importService).importCsv(inputStream);
    }

    @Test
    @DisplayName("importCsv: должен оборачивать IOException в UncheckedIOException")
    void importCsv_WhenIOExceptionOccurs_ShouldThrowUncheckedIOException() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getInputStream()).thenThrow(new IOException("Ошибка чтения файла"));

        assertThrows(UncheckedIOException.class, () -> controller.importCsv(file));
        verifyNoInteractions(importService);
    }

    @Test
    @DisplayName("delete: должен вызывать service.delete и возвращать 204 No Content")
    void delete_ShouldCallServiceAndReturnNoContent() {
        doNothing().when(service).delete(10L);

        ResponseEntity<Void> response = controller.delete(10L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(service).delete(10L);
    }
}
