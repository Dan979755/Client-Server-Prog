package ru.university.equiprent.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.CabinStatusResponse;
import ru.university.equiprent.dto.ManualControlRequest;
import ru.university.equiprent.dto.NotificationEvent;
import ru.university.equiprent.exception.InvalidRequestException;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.model.ActuatorType;
import ru.university.equiprent.model.Bus;
import ru.university.equiprent.model.ManualOverride;
import ru.university.equiprent.repository.ManualOverrideRepository;

/**
 * Ручное управление салоном: команда устройству заменяет автоматику, пока её не отменят.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ManualControlService {
    private final ManualOverrideRepository overrideRepository;
    private final BusService busService;
    private final CabinService cabinService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public CabinStatusResponse apply(Long busId, ManualControlRequest request) {
        Bus bus = busService.getEntity(busId);
        checkConflicts(busId, request);

        ManualOverride override = overrideRepository.findByBusIdAndActuator(busId, request.actuator())
                .orElseGet(() -> ManualOverride.builder().bus(bus).actuator(request.actuator()).build());
        override.setEnabled(request.enabled());
        override.setMusicType(request.musicType());
        override.setCreatedBy(currentUser());
        override.setCreatedAt(LocalDateTime.now());
        overrideRepository.save(override);

        String message = String.format("%s: %s %s вручную%s", currentUser(), request.actuator(),
                request.enabled() ? "включено" : "выключено",
                request.musicType() != null ? " (" + request.musicType() + ")" : "");
        log.info("[Автобус #{}] {}", busId, message);
        eventPublisher.publishEvent(NotificationEvent.of("MANUAL_CONTROL", busId, message));
        return cabinService.getCabinStatus(busId);
    }

    // Вернуть устройство под автоматическое управление
    @Transactional
    public CabinStatusResponse reset(Long busId, ActuatorType actuator) {
        busService.getEntity(busId);
        ManualOverride override = overrideRepository.findByBusIdAndActuator(busId, actuator)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Для " + actuator + " нет ручной команды в автобусе " + busId));
        overrideRepository.delete(override);
        log.info("[Автобус #{}] {} возвращено в автоматический режим ({})", busId, actuator, currentUser());
        eventPublisher.publishEvent(NotificationEvent.of("MANUAL_CONTROL", busId,
                actuator + " возвращено в автоматический режим"));
        return cabinService.getCabinStatus(busId);
    }

    @Transactional
    public CabinStatusResponse resetAll(Long busId) {
        busService.getEntity(busId);
        List<ManualOverride> overrides = overrideRepository.findByBusId(busId);
        overrideRepository.deleteAll(overrides);
        log.info("[Автобус #{}] Сняты все ручные команды ({}), пользователь {}", busId, overrides.size(), currentUser());
        eventPublisher.publishEvent(NotificationEvent.of("MANUAL_CONTROL", busId,
                "Все устройства возвращены в автоматический режим"));
        return cabinService.getCabinStatus(busId);
    }

    // Кондиционер и обогрев одновременно работать не должны
    private void checkConflicts(Long busId, ManualControlRequest request) {
        if (!request.enabled()) {
            return;
        }
        ActuatorType opposite = switch (request.actuator()) {
            case AIR_CONDITIONER -> ActuatorType.HEATER;
            case HEATER -> ActuatorType.AIR_CONDITIONER;
            default -> null;
        };
        if (opposite == null) {
            return;
        }
        overrideRepository.findByBusIdAndActuator(busId, opposite)
                .filter(ManualOverride::isEnabled)
                .ifPresent(o -> {
                    throw new InvalidRequestException(
                            "Нельзя включить " + request.actuator() + ": вручную уже включено " + opposite);
                });
    }

    private String currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : "system";
    }
}
