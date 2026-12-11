package ru.university.equiprent.service;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.ActuatorStateDto;
import ru.university.equiprent.dto.SensorDataRequest;
import ru.university.equiprent.dto.SensorReadingResponse;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.mapper.SensorMapper;
import ru.university.equiprent.model.Bus;
import ru.university.equiprent.model.Sensor;
import ru.university.equiprent.model.SensorType;
import ru.university.equiprent.repository.BusRepository;
import ru.university.equiprent.repository.SensorRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class SensorService {
    private final SensorRepository sensorRepository;
    private final BusRepository busRepository;
    private final ClimateControlService climateControlService;

    // Приём показания датчика и автоматическая реакция системы
    @Transactional
    public SensorReadingResponse saveSensorReading(SensorDataRequest request) {
        Bus bus = busRepository.findById(request.busId())
                .orElseThrow(() -> {
                    log.warn("Показание отклонено: автобус ID={} не найден", request.busId());
                    return new ResourceNotFoundException("Автобус с ID " + request.busId() + " не найден");
                });

        Sensor saved = sensorRepository.save(Sensor.builder()
                .bus(bus)
                .type(request.sensorType())
                .value(request.value())
                .timestamp(LocalDateTime.now())
                .build());
        log.debug("Записано показание ID={}: автобус {}, {} = {}",
                saved.getId(), bus.getId(), request.sensorType(), request.value());

        // Пересчитываем состояние устройств и пишем решение в лог
        climateControlService.evaluate(bus.getMode(), latestValues(bus.getId())).stream()
                .filter(ActuatorStateDto::enabled)
                .forEach(state -> log.info("[Автобус #{}] {}: ВКЛ — {}", bus.getId(), state.actuator(), state.detail()));

        return SensorMapper.toResponse(saved);
    }

    // Последние значения всех датчиков автобуса
    @Transactional(readOnly = true)
    public Map<SensorType, Double> latestValues(Long busId) {
        Map<SensorType, Double> values = new EnumMap<>(SensorType.class);
        for (SensorType type : SensorType.values()) {
            sensorRepository.findTopByBusIdAndTypeOrderByTimestampDesc(busId, type)
                    .ifPresent(s -> values.put(type, s.getValue()));
        }
        return values;
    }
}
