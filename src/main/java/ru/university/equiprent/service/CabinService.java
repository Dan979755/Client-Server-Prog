package ru.university.equiprent.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.CabinStatusResponse;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.mapper.ModeMapper;
import ru.university.equiprent.model.Bus;
import ru.university.equiprent.model.Mode;
import ru.university.equiprent.model.SensorType;
import ru.university.equiprent.repository.BusRepository;
import ru.university.equiprent.repository.ManualOverrideRepository;
import ru.university.equiprent.repository.SensorRepository;

/**
 * Текущее состояние салона: последние показания датчиков, цели режима и устройства.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CabinService {
    private final BusRepository busRepository;
    private final SensorRepository sensorRepository;
    private final ClimateControlService climateControlService;
    private final ManualOverrideRepository overrideRepository;

    @Transactional(readOnly = true)
    public CabinStatusResponse getCabinStatus(Long busId) {
        Bus bus = busRepository.findById(busId)
                .orElseThrow(() -> {
                    log.warn("Запрос статуса салона: автобус ID={} не найден", busId);
                    return new ResourceNotFoundException("Автобус с ID " + busId + " не найден");
                });
        Mode mode = bus.getMode();

        List<CabinStatusResponse.SensorReadingDto> readings = new ArrayList<>();
        Map<SensorType, Double> values = new EnumMap<>(SensorType.class);
        for (SensorType type : SensorType.values()) {
            sensorRepository.findTopByBusIdAndTypeOrderByTimestampDesc(busId, type).ifPresent(s -> {
                values.put(type, s.getValue());
                readings.add(new CabinStatusResponse.SensorReadingDto(
                        type, s.getValue(), ModeMapper.targetFor(mode, type), s.getTimestamp()));
            });
        }

        log.debug("Статус салона автобуса ID={}: датчиков с данными {}", busId, readings.size());
        return new CabinStatusResponse(
                bus.getId(),
                bus.getModel(),
                bus.getLocation(),
                mode != null ? mode.getId() : null,
                mode != null ? mode.getModeType() : null,
                mode != null ? mode.getMusicType() : null,
                readings,
                ModeMapper.targets(mode),
                climateControlService.evaluate(mode, values, overrideRepository.findByBusId(busId)),
                LocalDateTime.now());
    }
}
