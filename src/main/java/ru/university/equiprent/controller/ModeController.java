package ru.university.equiprent.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PreAuthorize("hasAuthority('MODE:READ')")
    public List<ModeResponse> getAll() {
        return modeService.getAllModes();
    }

    @PreAuthorize("hasAuthority('MODE:READ')")
    public ModeResponse get(Long id) {
        return modeService.getById(id);
    }

    @PreAuthorize("hasAuthority('MODE:WRITE')")
    public ModeResponse create(ModeRequest request) {
        return modeService.create(request);
    }

    @PreAuthorize("hasAuthority('MODE:WRITE')")
    public ModeResponse update(Long id, ModeRequest request) {
        return modeService.update(id, request);
    }

    @PreAuthorize("hasAuthority('MODE:WRITE')")
    public ModeResponse updateSettings(Long id, ModeSettingsRequest request) {
        return modeService.updateModeSettings(id, request);
    }

    @PreAuthorize("hasAuthority('MODE:DELETE')")
    public ResponseEntity<Void> delete(Long id) {
        modeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAuthority('MODE:WRITE')")
    public ModesYamlConfig.YamlSyncResult reloadYaml() {
        return yamlModeImportService.syncFromDefaultFile();
    }

    @PreAuthorize("hasAuthority('MODE:WRITE')")
    public ModesYamlConfig.YamlSyncResult uploadYaml(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("Файл пустой");
        }
        return yamlModeImportService.syncFromUploadedFile(file);
    }
}
