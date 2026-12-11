package ru.university.equiprent.config;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.model.Bus;
import ru.university.equiprent.model.Mode;
import ru.university.equiprent.model.ModeType;
import ru.university.equiprent.model.Sensor;
import ru.university.equiprent.model.SensorType;
import ru.university.equiprent.repository.BusRepository;
import ru.university.equiprent.repository.ModeRepository;
import ru.university.equiprent.repository.SensorRepository;
import ru.university.equiprent.service.YamlModeImportService;

/**
 * При старте: загружает режимы из modes.yaml и, если автобусов нет, создаёт тестовый автобус.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Profile("!test")
public class SmartBusInitializer implements CommandLineRunner {
    private final YamlModeImportService yamlModeImportService;
    private final BusRepository busRepository;
    private final ModeRepository modeRepository;
    private final SensorRepository sensorRepository;

    @Override
    public void run(String... args) {
        yamlModeImportService.syncFromDefaultFile();

        if (busRepository.count() > 0) {
            return;
        }
        Mode autoMode = modeRepository.findByModeType(ModeType.AUTO).orElse(null);
        Bus bus = busRepository.save(Bus.builder()
                .model("ЛиАЗ-5292 (умный маршрут №4)")
                .location("г. Набережные Челны, пр. Мира")
                .mode(autoMode)
                .build());

        LocalDateTime now = LocalDateTime.now();
        sensorRepository.saveAll(List.of(
                reading(bus, SensorType.TEMP, 20.5, now.minusMinutes(20)),
                reading(bus, SensorType.TEMP, 22.0, now.minusMinutes(10)),
                reading(bus, SensorType.TEMP, 23.2, now),
                reading(bus, SensorType.CO2, 680.0, now),
                reading(bus, SensorType.HUMIDITY, 48.0, now),
                reading(bus, SensorType.LIGHT, 250.0, now)));
        log.info("Создан тестовый автобус ID={} ({}) с начальными показаниями датчиков", bus.getId(), bus.getModel());
    }

    private Sensor reading(Bus bus, SensorType type, double value, LocalDateTime time) {
        return Sensor.builder().bus(bus).type(type).value(value).timestamp(time).build();
    }
}
