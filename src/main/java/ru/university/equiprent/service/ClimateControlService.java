package ru.university.equiprent.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.ActuatorStateDto;
import ru.university.equiprent.model.ActuatorType;
import ru.university.equiprent.model.Mode;
import ru.university.equiprent.model.ModeType;
import ru.university.equiprent.model.SensorType;

/**
 * Автоматическое управление салоном: по последним показаниям датчиков и целям режима
 * решает, какие устройства включить.
 *
 * Допуски зависят от режима:
 * COMFORT — самые строгие (держим климат точно), AUTO — средние,
 * ECO — широкие (устройства включаются реже, экономия энергии; музыка выключена).
 */
@Slf4j
@Service
public class ClimateControlService {

    public List<ActuatorStateDto> evaluate(Mode mode, Map<SensorType, Double> values) {
        List<ActuatorStateDto> result = new ArrayList<>();
        if (mode == null) {
            for (ActuatorType type : ActuatorType.values()) {
                result.add(new ActuatorStateDto(type, false, "Режим не назначен"));
            }
            return result;
        }

        Tolerance tolerance = Tolerance.of(mode.getModeType());
        Double temp = values.get(SensorType.TEMP);
        Double co2 = values.get(SensorType.CO2);
        Double humidity = values.get(SensorType.HUMIDITY);
        Double light = values.get(SensorType.LIGHT);

        // Температура: кондиционер или обогрев
        if (temp == null || mode.getTargetTemp() == null) {
            result.add(new ActuatorStateDto(ActuatorType.AIR_CONDITIONER, false, "Нет данных о температуре"));
            result.add(new ActuatorStateDto(ActuatorType.HEATER, false, "Нет данных о температуре"));
        } else {
            boolean cooling = temp > mode.getTargetTemp() + tolerance.temp();
            boolean heating = temp < mode.getTargetTemp() - tolerance.temp();
            result.add(new ActuatorStateDto(ActuatorType.AIR_CONDITIONER, cooling,
                    cooling ? String.format("%.1f °C выше цели %.1f °C", temp, mode.getTargetTemp())
                            : "Температура в норме или ниже цели"));
            result.add(new ActuatorStateDto(ActuatorType.HEATER, heating,
                    heating ? String.format("%.1f °C ниже цели %.1f °C", temp, mode.getTargetTemp())
                            : "Температура в норме или выше цели"));
        }

        // CO2: вентиляция
        if (co2 == null || mode.getTargetCo2() == null) {
            result.add(new ActuatorStateDto(ActuatorType.VENTILATION, false, "Нет данных о CO2"));
        } else {
            boolean ventilation = co2 > mode.getTargetCo2() + tolerance.co2();
            result.add(new ActuatorStateDto(ActuatorType.VENTILATION, ventilation,
                    ventilation ? String.format("CO2 %.0f ppm выше цели %.0f ppm", co2, mode.getTargetCo2())
                            : "CO2 в норме"));
        }

        // Влажность: увлажнитель
        if (humidity == null || mode.getTargetHumidity() == null) {
            result.add(new ActuatorStateDto(ActuatorType.HUMIDIFIER, false, "Нет данных о влажности"));
        } else {
            boolean humidifier = humidity < mode.getTargetHumidity() - tolerance.humidity();
            result.add(new ActuatorStateDto(ActuatorType.HUMIDIFIER, humidifier,
                    humidifier ? String.format("Влажность %.0f%% ниже цели %.0f%%", humidity, mode.getTargetHumidity())
                            : "Влажность в норме"));
        }

        // Освещённость: свет в салоне
        if (light == null || mode.getTargetLight() == null) {
            result.add(new ActuatorStateDto(ActuatorType.LIGHT, false, "Нет данных об освещённости"));
        } else {
            boolean lightOn = light < mode.getTargetLight();
            result.add(new ActuatorStateDto(ActuatorType.LIGHT, lightOn,
                    lightOn ? String.format("Освещённость %.0f лк ниже цели %.0f лк", light, mode.getTargetLight())
                            : "Достаточно естественного света"));
        }

        // Музыка: играет жанр режима, в ECO выключена
        boolean music = mode.getModeType() != ModeType.ECO && mode.getMusicType() != null;
        result.add(new ActuatorStateDto(ActuatorType.MUSIC, music,
                music ? "Играет " + mode.getMusicType() : "Музыка выключена в режиме " + mode.getModeType()));

        return result;
    }

    // Допустимые отклонения от целевых значений
    private record Tolerance(double temp, double co2, double humidity) {
        static Tolerance of(ModeType type) {
            return switch (type) {
                case COMFORT -> new Tolerance(0.5, 0, 3);
                case AUTO -> new Tolerance(1.0, 50, 5);
                case ECO -> new Tolerance(2.0, 150, 10);
            };
        }
    }
}
