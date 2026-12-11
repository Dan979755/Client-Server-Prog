package ru.university.equiprent.service;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.ActuatorStateDto;
import ru.university.equiprent.dto.NotificationEvent;
import ru.university.equiprent.dto.SensorDataRequest;
import ru.university.equiprent.dto.SensorReadingResponse;
import ru.university.equiprent.dto.SensorUpdateRequest;
import ru.university.equiprent.exception.InvalidSensorValueException;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.mapper.SensorMapper;
import ru.university.equiprent.model.Bus;
import ru.university.equiprent.model.Sensor;
import ru.university.equiprent.model.SensorType;
import ru.university.equiprent.repository.BusRepository;
import ru.university.equiprent.repository.ManualOverrideRepository;
import ru.university.equiprent.repository.SensorRepository;
import ru.university.equiprent.validation.SensorRanges;

@Slf4j
@Service
@RequiredArgsConstructor
public class SensorService {
    private final SensorRepository sensorRepository;
    private final BusRepository busRepository;
    private final ClimateControlService climateControlService;
    private final ManualOverrideRepository overrideRepository;
    private final ApplicationEventPublisher eventPublisher;

    // Приём показания датчика и автоматическая реакция системы
    @Transactional
    public SensorReadingResponse saveSensorReading(SensorDataRequest request) {
        // повторная проверка диапазона: показания приходят не только через API, но и от симулятора
        if (!SensorRanges.isValid(request.sensorType(), request.value())) {
            log.warn("Показание отклонено: {} = {} вне диапазона", request.sensorType(), request.value());
            throw new InvalidSensorValueException(request.sensorType(), request.value());
        }
        Bus bus = busRepository.findById(request.busId())
                .orElseThrow(() -> {
                    log.warn("Показание отклонено: автобус ID={} не найден", request.busId());
                    return new ResourceNotFoundException("Автобус с ID " + request.busId() + " не найден");
                });

        Double previous = sensorRepository.findTopByBusIdAndTypeOrderByTimestampDesc(bus.getId(), request.sensorType())
                .map(Sensor::getValue).orElse(null);

        Sensor saved = sensorRepository.save(Sensor.builder()
                .bus(bus)
                .type(request.sensorType())
                .value(request.value())
                .timestamp(LocalDateTime.now())
                .build());
        log.debug("Записано показание ID={}: автобус {}, {} = {}",
                saved.getId(), bus.getId(), request.sensorType(), request.value());

        // Пересчитываем состояние устройств и пишем решение в лог
        checkCriticalLevel(bus.getId(), request.sensorType(), previous, request.value());

        climateControlService.evaluate(bus.getMode(), latestValues(bus.getId()), overrideRepository.findByBusId(bus.getId()))
                .stream()
                .filter(ActuatorStateDto::enabled)
                .forEach(state -> log.info("[Автобус #{}] {}: ВКЛ — {}", bus.getId(), state.actuator(), state.detail()));

        return SensorMapper.toResponse(saved);
    }

    /**
     * Тревога, если показание перешло в опасную зону (уведомление только при переходе,
     * чтобы не слать одно и то же каждые 30 секунд).
     */
    private void checkCriticalLevel(Long busId, SensorType type, Double previous, Double value) {
        String problem = criticalProblem(type, value);
        if (problem == null || criticalProblem(type, previous) != null) {
            return;
        }
        String message = String.format("%s = %.1f — %s", type, value, problem);
        log.warn("[Автобус #{}] ТРЕВОГА: {}", busId, message);
        eventPublisher.publishEvent(NotificationEvent.of("CABIN_ALERT", busId, message));
    }

    private String criticalProblem(SensorType type, Double value) {
        if (value == null) {
            return null;
        }
        return switch (type) {
            case CO2 -> value > 1000 ? "критический уровень CO2, нужна усиленная вентиляция" : null;
            case TEMP -> value > 30 ? "перегрев салона" : value < 10 ? "переохлаждение салона" : null;
            case HUMIDITY -> value < 25 ? "слишком сухой воздух" : value > 75 ? "слишком влажный воздух" : null;
            case LIGHT -> null;
        };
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

    // ===== CRUD показаний =====

    @Transactional(readOnly = true)
    public Page<SensorReadingResponse> search(Long busId, SensorType type, Pageable pageable) {
        Page<Sensor> page;
        if (busId != null && type != null) {
            page = sensorRepository.findByBusIdAndType(busId, type, pageable);
        } else if (busId != null) {
            page = sensorRepository.findByBusId(busId, pageable);
        } else if (type != null) {
            page = sensorRepository.findByType(type, pageable);
        } else {
            page = sensorRepository.findAll(pageable);
        }
        return page.map(SensorMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public SensorReadingResponse getById(Long id) {
        return SensorMapper.toResponse(getEntity(id));
    }

    @Transactional
    public SensorReadingResponse update(Long id, SensorUpdateRequest request) {
        Sensor sensor = getEntity(id);
        if (!SensorRanges.isValid(sensor.getType(), request.value())) {
            throw new InvalidSensorValueException(sensor.getType(), request.value());
        }
        Double old = sensor.getValue();
        sensor.setValue(request.value());
        log.info("Показание ID={} ({}) исправлено: {} -> {}", id, sensor.getType(), old, request.value());
        return SensorMapper.toResponse(sensorRepository.save(sensor));
    }

    @Transactional
    public void delete(Long id) {
        Sensor sensor = getEntity(id);
        sensorRepository.delete(sensor);
        log.info("Показание датчика ID={} удалено", id);
    }

    private Sensor getEntity(Long id) {
        return sensorRepository.findById(id).orElseThrow(() -> {
            log.warn("Показание датчика ID={} не найдено", id);
            return new ResourceNotFoundException("Показание датчика с ID " + id + " не найдено");
        });
    }
}
