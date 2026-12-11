package ru.university.equiprent.dto;

import java.time.LocalDateTime;

// Запрос на асинхронное формирование XLSX-отчёта по автобусу за период
public record ReportRequestedEvent(String reportId, LocalDateTime requestedAt,
        Long busId, LocalDateTime from, LocalDateTime to) {

}
