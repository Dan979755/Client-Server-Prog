package ru.university.equiprent.scheduler;

import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.SensorDataRequest;
import ru.university.equiprent.model.Bus;
import ru.university.equiprent.model.SensorType;
import ru.university.equiprent.repository.BusRepository;
import ru.university.equiprent.service.SensorService;

/**
 * Имитация IoT-датчиков: раз в app.simulator.rate-ms отправляет показания по каждому автобусу.
 * Отключается в application.yaml: app.simulator.enabled=false
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SensorSimulatorScheduler {
    private final SensorService sensorService;
    private final BusRepository busRepository;

    @Value("${app.simulator.enabled:true}")
    private boolean enabled;

    @Scheduled(fixedRateString = "${app.simulator.rate-ms:30000}", initialDelay = 10000)
    public void simulateIoTSensors() {
        if (!enabled) {
            return;
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (Bus bus : busRepository.findAll()) {
            try {
                send(bus.getId(), SensorType.TEMP, Math.round(random.nextDouble(17.0, 27.0) * 10.0) / 10.0);
                send(bus.getId(), SensorType.CO2, (double) Math.round(random.nextDouble(450.0, 950.0)));
                send(bus.getId(), SensorType.HUMIDITY, (double) Math.round(random.nextDouble(35.0, 62.0)));
                send(bus.getId(), SensorType.LIGHT, (double) Math.round(random.nextDouble(100.0, 500.0)));
                log.debug("Симулятор отправил пакет показаний для автобуса #{}", bus.getId());
            } catch (Exception e) {
                log.error("Ошибка симулятора датчиков для автобуса #{}: {}", bus.getId(), e.getMessage());
            }
        }
    }

    private void send(Long busId, SensorType type, Double value) {
        sensorService.saveSensorReading(new SensorDataRequest(busId, type, value));
    }
}
