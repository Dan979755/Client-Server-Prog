package ru.university.equiprent.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.ChartPointDto;
import ru.university.equiprent.dto.SensorChartResponse;
import ru.university.equiprent.exception.InvalidRequestException;
import ru.university.equiprent.mapper.ModeMapper;
import ru.university.equiprent.model.Bus;
import ru.university.equiprent.model.Sensor;
import ru.university.equiprent.model.SensorType;
import ru.university.equiprent.repository.SensorRepository;

/**
 * Данные для графиков: показания за период усредняются по интервалам (по умолчанию 10 минут),
 * чтобы график был читаемым даже при показаниях каждые 30 секунд.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SensorChartService {
    private final SensorRepository sensorRepository;
    private final BusService busService;

    @Transactional(readOnly = true)
    public SensorChartResponse chart(Long busId, SensorType type, LocalDateTime from, LocalDateTime to, int bucketMinutes) {
        Bus bus = busService.getEntity(busId);
        LocalDateTime periodTo = to != null ? to : LocalDateTime.now();
        LocalDateTime periodFrom = from != null ? from : periodTo.minusHours(24);
        if (!periodFrom.isBefore(periodTo)) {
            throw new InvalidRequestException("Начало периода должно быть раньше конца");
        }
        if (bucketMinutes < 1 || bucketMinutes > 1440) {
            throw new InvalidRequestException("Интервал усреднения — от 1 до 1440 минут");
        }

        List<Sensor> readings = sensorRepository.findByBusIdAndTypeAndTimestampBetweenOrderByTimestampAsc(
                busId, type, periodFrom, periodTo);

        // группируем по интервалам: номер интервала -> [сумма, количество]
        Map<Long, double[]> buckets = new TreeMap<>();
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        double sum = 0;
        for (Sensor s : readings) {
            long bucket = Duration.between(periodFrom, s.getTimestamp()).toMinutes() / bucketMinutes;
            double[] acc = buckets.computeIfAbsent(bucket, k -> new double[2]);
            acc[0] += s.getValue();
            acc[1]++;
            min = Math.min(min, s.getValue());
            max = Math.max(max, s.getValue());
            sum += s.getValue();
        }
        List<ChartPointDto> points = new ArrayList<>();
        buckets.forEach((bucket, acc) -> points.add(new ChartPointDto(
                periodFrom.plusMinutes(bucket * bucketMinutes), round(acc[0] / acc[1]))));

        log.debug("График {} автобуса {}: показаний {}, точек {}", type, busId, readings.size(), points.size());
        boolean empty = readings.isEmpty();
        return new SensorChartResponse(busId, type, unit(type), periodFrom, periodTo, bucketMinutes,
                empty ? null : round(min),
                empty ? null : round(max),
                empty ? null : round(sum / readings.size()),
                ModeMapper.targetFor(bus.getMode(), type),
                points);
    }

    public static String unit(SensorType type) {
        return switch (type) {
            case TEMP -> "°C";
            case CO2 -> "ppm";
            case HUMIDITY -> "%";
            case LIGHT -> "лк";
        };
    }

    private static double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
