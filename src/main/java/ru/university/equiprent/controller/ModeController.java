package ru.university.equiprent.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.api.ModeApi;
import ru.university.equiprent.dto.ModeRequest;
import ru.university.equiprent.dto.ModeResponse;
import ru.university.equiprent.dto.ModeSettingsRequest;
import ru.university.equiprent.dto.ModesYamlConfig;
import ru.university.equiprent.exception.InvalidFileException;
import ru.university.equiprent.service.ModeService;
import ru.university.equiprent.service.YamlModeImportService;

@RequiredArgsConstructor
@RestController
public class ModeController implements ModeApi {
    private final ModeService modeService;
    private final YamlModeImportService yamlModeImportService;

    public List<ModeResponse> getAll() {
        return modeService.getAllModes();
    }

    public ModeResponse get(Long id) {
        return modeService.getById(id);
    }

    public ModeResponse create(ModeRequest request) {
        return modeService.create(request);
    }

    public ModeResponse update(Long id, ModeRequest request) {
        return modeService.update(id, request);
    }

    public ModeResponse updateSettings(Long id, ModeSettingsRequest request) {
        return modeService.updateModeSettings(id, request);
    }

    public ResponseEntity<Void> delete(Long id) {
        modeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    public ModesYamlConfig.YamlSyncResult reloadYaml() {
        return yamlModeImportService.syncFromDefaultFile();
    }

    public ModesYamlConfig.YamlSyncResult uploadYaml(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("Файл пустой");
        }
        return yamlModeImportService.syncFromUploadedFile(file);
    }
}
