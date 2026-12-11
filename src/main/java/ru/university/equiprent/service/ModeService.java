package ru.university.equiprent.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.ModeResponse;
import ru.university.equiprent.dto.ModeSettingsRequest;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.mapper.ModeMapper;
import ru.university.equiprent.model.Mode;
import ru.university.equiprent.repository.ModeRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModeService {
    private final ModeRepository modeRepository;

    @Transactional(readOnly = true)
    public List<ModeResponse> getAllModes() {
        return modeRepository.findAll().stream().map(ModeMapper::toResponse).toList();
    }

    // Изменение настроек режима: обновляются только переданные поля
    @Transactional
    public ModeResponse updateModeSettings(Long modeId, ModeSettingsRequest request) {
        Mode mode = getEntity(modeId);
        if (request.musicType() != null) mode.setMusicType(request.musicType());
        if (request.targetTemp() != null) mode.setTargetTemp(request.targetTemp());
        if (request.targetHumidity() != null) mode.setTargetHumidity(request.targetHumidity());
        if (request.targetCo2() != null) mode.setTargetCo2(request.targetCo2());
        if (request.targetLight() != null) mode.setTargetLight(request.targetLight());

        Mode updated = modeRepository.save(mode);
        log.info("Настройки режима {} (ID={}) обновлены: temp={}, humidity={}, co2={}, light={}, music={}",
                updated.getModeType(), modeId, updated.getTargetTemp(), updated.getTargetHumidity(),
                updated.getTargetCo2(), updated.getTargetLight(), updated.getMusicType());
        return ModeMapper.toResponse(updated);
    }

    public Mode getEntity(Long modeId) {
        return modeRepository.findById(modeId).orElseThrow(() -> {
            log.warn("Режим ID={} не найден", modeId);
            return new ResourceNotFoundException("Режим с ID " + modeId + " не найден");
        });
    }
}
