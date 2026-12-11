package ru.university.equiprent.service;

import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.ModeRequest;
import ru.university.equiprent.dto.ModeResponse;
import ru.university.equiprent.dto.ModeSettingsRequest;
import ru.university.equiprent.dto.NotificationEvent;
import ru.university.equiprent.exception.DuplicateResourceException;
import ru.university.equiprent.exception.ModeInUseException;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.mapper.ModeMapper;
import ru.university.equiprent.model.Mode;
import ru.university.equiprent.repository.BusRepository;
import ru.university.equiprent.repository.ModeRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModeService {
    private final ModeRepository modeRepository;
    private final BusRepository busRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public List<ModeResponse> getAllModes() {
        return modeRepository.findAll().stream().map(ModeMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ModeResponse getById(Long modeId) {
        return ModeMapper.toResponse(getEntity(modeId));
    }

    @Transactional
    public ModeResponse create(ModeRequest request) {
        if (modeRepository.findByModeType(request.modeType()).isPresent()) {
            throw new DuplicateResourceException("Режим " + request.modeType() + " уже существует");
        }
        Mode mode = Mode.builder().modeType(request.modeType()).build();
        apply(mode, request);
        Mode saved = modeRepository.save(mode);
        log.info("Создан режим {} (ID={})", saved.getModeType(), saved.getId());
        return ModeMapper.toResponse(saved);
    }

    // Полное изменение режима (все поля)
    @Transactional
    public ModeResponse update(Long modeId, ModeRequest request) {
        Mode mode = getEntity(modeId);
        modeRepository.findByModeType(request.modeType())
                .filter(other -> !other.getId().equals(modeId))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Режим " + request.modeType() + " уже существует");
                });
        mode.setModeType(request.modeType());
        apply(mode, request);
        log.info("Режим ID={} изменён полностью", modeId);
        return ModeMapper.toResponse(modeRepository.save(mode));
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
        eventPublisher.publishEvent(NotificationEvent.of("MODE_UPDATED", null,
                "Изменены настройки режима " + updated.getModeType()));
        return ModeMapper.toResponse(updated);
    }

    @Transactional
    public void delete(Long modeId) {
        Mode mode = getEntity(modeId);
        long buses = busRepository.countByModeId(modeId);
        if (buses > 0) {
            log.warn("Удаление режима {} отклонено: используется в {} автобусах", mode.getModeType(), buses);
            throw new ModeInUseException(mode.getModeType(), buses);
        }
        modeRepository.delete(mode);
        log.info("Режим {} (ID={}) удалён", mode.getModeType(), modeId);
    }

    public Mode getEntity(Long modeId) {
        return modeRepository.findById(modeId).orElseThrow(() -> {
            log.warn("Режим ID={} не найден", modeId);
            return new ResourceNotFoundException("Режим с ID " + modeId + " не найден");
        });
    }

    private void apply(Mode mode, ModeRequest request) {
        mode.setMusicType(request.musicType());
        mode.setTargetTemp(request.targetTemp());
        mode.setTargetHumidity(request.targetHumidity());
        mode.setTargetCo2(request.targetCo2());
        mode.setTargetLight(request.targetLight());
    }
}
