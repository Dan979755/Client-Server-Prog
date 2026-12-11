package ru.university.equiprent.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.BusRequest;
import ru.university.equiprent.dto.CsvImportResult;
import ru.university.equiprent.dto.CsvImportRowError;
import ru.university.equiprent.exception.InvalidFileException;
import ru.university.equiprent.model.ModeType;

/**
 * Массовая загрузка автобусов из CSV. Формат строки: model,location[,modeType]
 * Каждая строка сохраняется отдельно: ошибка в одной строке не мешает остальным.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BusImportService {
    private final BusService busService;

    public CsvImportResult importCsv(InputStream inputStream) {
        List<CsvImportRowError> errors = new ArrayList<>();
        int totalRows = 0;
        int imported = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.replace("﻿", "");
                if (line.isBlank() || (lineNumber == 1 && line.trim().toLowerCase().startsWith("model"))) {
                    continue;
                }
                totalRows++;
                String[] parts = line.split("[,;]");
                try {
                    if (parts.length < 2 || parts[0].isBlank() || parts[1].isBlank()) {
                        throw new IllegalArgumentException("Ожидается: model,location[,modeType]");
                    }
                    ModeType modeType = parts.length >= 3 && !parts[2].isBlank()
                            ? ModeType.valueOf(parts[2].trim().toUpperCase())
                            : ModeType.AUTO;
                    busService.create(new BusRequest(parts[0].trim(), parts[1].trim(), modeType));
                    imported++;
                } catch (Exception e) {
                    errors.add(new CsvImportRowError(lineNumber, line, e.getMessage()));
                }
            }
        } catch (IOException e) {
            throw new InvalidFileException("Не удалось прочитать CSV: " + e.getMessage());
        }
        log.info("Импорт автобусов из CSV: всего {}, загружено {}, ошибок {}", totalRows, imported, errors.size());
        return new CsvImportResult(totalRows, imported, errors.size(), errors);
    }
}
