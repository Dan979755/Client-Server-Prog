package ru.university.equiprent.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.BusRequest;
import ru.university.equiprent.dto.BusResponse;
import ru.university.equiprent.dto.NotificationEvent;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.mapper.BusMapper;
import ru.university.equiprent.model.Bus;
import ru.university.equiprent.model.Mode;
import ru.university.equiprent.model.ModeType;
import ru.university.equiprent.repository.BusRepository;
import ru.university.equiprent.repository.ModeRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class BusService {
    private final BusRepository busRepository;
    private final ModeRepository modeRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public Page<BusResponse> getAll(Pageable pageable) {
        return busRepository.findAll(pageable).map(BusMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public BusResponse getById(Long busId) {
        return BusMapper.toResponse(getEntity(busId));
    }

    @Transactional
    public BusResponse create(BusRequest request) {
        Bus bus = Bus.builder()
                .model(request.model().trim())
                .location(request.location() == null ? null : request.location().trim())
                .mode(findMode(request.modeType()))
                .build();
        Bus saved = busRepository.save(bus);
        log.info("Создан автобус ID={}, модель '{}', маршрут '{}', режим {}",
                saved.getId(), saved.getModel(), saved.getLocation(), modeTypeOf(saved));
        return BusMapper.toResponse(saved);
    }

    @Transactional
    public BusResponse update(Long busId, BusRequest request) {
        Bus bus = getEntity(busId);
        bus.setModel(request.model().trim());
        bus.setLocation(request.location() == null ? null : request.location().trim());
        if (request.modeType() != null) {
            bus.setMode(findMode(request.modeType()));
        }
        log.info("Обновлён автобус ID={}", busId);
        return BusMapper.toResponse(busRepository.save(bus));
    }

    // Переключение режима работы салона
    @Transactional
    public BusResponse switchMode(Long busId, ModeType modeType) {
        Bus bus = getEntity(busId);
        ModeType previous = modeTypeOf(bus);
        bus.setMode(findMode(modeType));
        log.info("Автобус ID={} переведён из режима {} в режим {}", busId, previous, modeType);
        eventPublisher.publishEvent(NotificationEvent.of("MODE_CHANGED", busId,
                "Режим салона: " + previous + " -> " + modeType));
        return BusMapper.toResponse(busRepository.save(bus));
    }

    @Transactional
    public void delete(Long busId) {
        Bus bus = getEntity(busId);
        busRepository.delete(bus);
        log.info("Автобус ID={} удалён вместе с показаниями датчиков", busId);
    }

    public Bus getEntity(Long busId) {
        return busRepository.findById(busId).orElseThrow(() -> {
            log.warn("Автобус ID={} не найден", busId);
            return new ResourceNotFoundException("Автобус с ID " + busId + " не найден");
        });
    }

    private Mode findMode(ModeType modeType) {
        ModeType type = modeType != null ? modeType : ModeType.AUTO;
        return modeRepository.findByModeType(type)
                .orElseThrow(() -> new ResourceNotFoundException("Режим " + type + " не найден"));
    }

    private ModeType modeTypeOf(Bus bus) {
        return bus.getMode() != null ? bus.getMode().getModeType() : null;
    }
}
