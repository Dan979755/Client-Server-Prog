package ru.university.equiprent.controller;

import java.io.IOException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.api.BusApi;
import ru.university.equiprent.dto.BusRequest;
import ru.university.equiprent.dto.BusResponse;
import ru.university.equiprent.dto.CsvImportResult;
import ru.university.equiprent.exception.InvalidFileException;
import ru.university.equiprent.model.ModeType;
import ru.university.equiprent.service.BusImportService;
import ru.university.equiprent.service.BusService;

@RequiredArgsConstructor
@RestController
public class BusController implements BusApi {
    private final BusService busService;
    private final BusImportService busImportService;

    public Page<BusResponse> getAll(Pageable pageable) {
        return busService.getAll(pageable);
    }

    public BusResponse get(Long id) {
        return busService.getById(id);
    }

    public BusResponse create(BusRequest request) {
        return busService.create(request);
    }

    public BusResponse update(Long id, BusRequest request) {
        return busService.update(id, request);
    }

    public BusResponse switchMode(Long id, ModeType modeType) {
        return busService.switchMode(id, modeType);
    }

    public ResponseEntity<Void> delete(Long id) {
        busService.delete(id);
        return ResponseEntity.noContent().build();
    }

    public CsvImportResult importCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("Файл пустой");
        }
        try {
            return busImportService.importCsv(file.getInputStream());
        } catch (IOException e) {
            throw new InvalidFileException("Не удалось прочитать файл: " + e.getMessage());
        }
    }
}
