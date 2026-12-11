package ru.university.equiprent.dto;

import java.time.LocalDateTime;

/**
 * Уведомление: уходит в SSE-ленту /api/notifications/stream и в лог.
 * type: CABIN_ALERT, MANUAL_CONTROL, MODE_CHANGED, MODE_UPDATED, REPORT_READY
 */
public record NotificationEvent(
    String type,
    Long busId,
    String message,
    LocalDateTime createdAt
) {
    public static NotificationEvent of(String type, Long busId, String message) {
        return new NotificationEvent(type, busId, message, LocalDateTime.now());
    }
}
