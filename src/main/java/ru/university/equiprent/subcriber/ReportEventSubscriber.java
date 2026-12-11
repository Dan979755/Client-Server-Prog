package ru.university.equiprent.subcriber;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.NotificationEvent;
import ru.university.equiprent.dto.ReportComplitedEvent;
import ru.university.equiprent.dto.ReportRequestedEvent;
import ru.university.equiprent.report.TelemetryReportService;

/**
 * Асинхронно формирует XLSX по событию ReportRequestedEvent, сохраняет файл
 * и сообщает о готовности в SSE-ленту (report-ready и notification).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReportEventSubscriber {
    private final ApplicationEventPublisher eventPublisher;
    private final TelemetryReportService reportService;

    @Async("taskExecutor")
    @EventListener
    public void handleReportRequested(ReportRequestedEvent event) {
        log.info("[Поток : {}] Начата генерация отчета {} по автобусу {} за {} — {}",
                Thread.currentThread().getName(), event.reportId(), event.busId(), event.from(), event.to());
        try {
            byte[] content = reportService.generateXlsx(event.busId(), event.from(), event.to(), 10);
            reportService.saveToFile(event.reportId(), content);
            String url = "/api/reports/files/" + event.reportId();
            log.info("[Поток : {}] Выполнена генерация отчета {}", Thread.currentThread().getName(), event.reportId());
            eventPublisher.publishEvent(new ReportComplitedEvent(event.reportId(), "COMPLETED", url));
            eventPublisher.publishEvent(NotificationEvent.of("REPORT_READY", event.busId(),
                    "Отчёт готов: " + url));
        } catch (Exception e) {
            log.error("[Поток : {}] Ошибка генерации отчета {}: {}",
                    Thread.currentThread().getName(), event.reportId(), e.getMessage(), e);
            eventPublisher.publishEvent(new ReportComplitedEvent(event.reportId(), "FAILED: " + e.getMessage(), null));
        }
    }
}
