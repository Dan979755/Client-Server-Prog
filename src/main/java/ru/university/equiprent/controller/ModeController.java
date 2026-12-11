package ru.university.equiprent.controller;

import java.util.List;

import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.api.ModeApi;
import ru.university.equiprent.dto.ModeResponse;
import ru.university.equiprent.dto.ModeSettingsRequest;
import ru.university.equiprent.service.ModeService;

@RequiredArgsConstructor
@RestController
public class ModeController implements ModeApi {
    private final ModeService modeService;

    public List<ModeResponse> getAll() {
        return modeService.getAllModes();
    }

    public ModeResponse updateSettings(Long id, ModeSettingsRequest request) {
        return modeService.updateModeSettings(id, request);
    }
}
