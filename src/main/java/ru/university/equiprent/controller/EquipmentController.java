package ru.university.equiprent.controller;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.api.EquipmentApi;
import ru.university.equiprent.dto.CsvImportResult;
import ru.university.equiprent.dto.EquipmentRequest;
import ru.university.equiprent.dto.EquipmentResponse;
import ru.university.equiprent.model.EquipmentStatus;
import ru.university.equiprent.report.EquipmentImportService;
import ru.university.equiprent.service.EquipmentService;

@RequiredArgsConstructor
@RestController
public class EquipmentController implements EquipmentApi {
    private final EquipmentService service;
    private final EquipmentImportService importService;

    public Page<EquipmentResponse> getAll(Long categoryId,
            EquipmentStatus status,
            String title, Pageable pageable) {
        return service.search(categoryId,
                status,
                title, pageable);
    }

    public EquipmentResponse get(Long id) {
        return service.findById(id);
    }

    public List<EquipmentResponse> getAllAvailable() {
        return service.findAllAvailable();
    }

    public EquipmentResponse create(EquipmentRequest request) {
        return service.create(request);
    }

    public EquipmentResponse update(EquipmentRequest request, Long id) {
        return service.update(request, id);
    }

    public String uploadPhoto(Long id, MultipartFile file) {
        return service.uploadPhoto(id, file);
    }

    public CsvImportResult importCsv(MultipartFile file) {
        try {
            return importService.importCsv(file.getInputStream());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public ResponseEntity<Void> delete(Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

}
