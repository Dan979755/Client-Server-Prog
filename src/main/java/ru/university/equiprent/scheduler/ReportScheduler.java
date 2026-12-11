package ru.university.equiprent.scheduler;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.ReportRequestedEvent;
import ru.university.equiprent.model.Bus;
import ru.university.equiprent.repository.BusRepository;

/**
 * Каждое утро формирует XLSX-отчёт за прошедшие сутки по каждому автобусу.
 * Расписание — app.schedule.daily-report в application.yaml.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReportScheduler {

    private final ApplicationEventPublisher eventPublisher;
    private final BusRepository busRepository;

    @Scheduled(cron = "${app.schedule.daily-report:0 0 7 * * *}")
    public void scheduleReportGeneration() {
        LocalDateTime to = LocalDate.now().atStartOfDay();
        LocalDateTime from = to.minusDays(1);
        for (Bus bus : busRepository.findAll()) {
            String reportId = UUID.randomUUID().toString();
            log.info("[Поток : {}] Инициирована генерация суточного отчета {} по автобусу {}",
                    Thread.currentThread().getName(), reportId, bus.getId());
            eventPublisher.publishEvent(new ReportRequestedEvent(reportId, LocalDateTime.now(), bus.getId(), from, to));
        }
    }
}
