package ru.university.equiprent.api;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ru.university.equiprent.dto.NotificationEvent;

@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Уведомления: тревоги в салоне, ручные команды, смена режимов, готовые отчёты")
public interface NotificationApi {
        @Operation(summary = "SSE-лента уведомлений в реальном времени",
                        description = "События: notification (тревоги, команды, режимы) и report-ready (отчёт сформирован)")
        @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
        public SseEmitter stream();

        @Operation(summary = "Последние уведомления", description = "Можно отфильтровать по автобусу")
        @GetMapping
        public List<NotificationEvent> recent(@RequestParam(required = false) Long busId,
                        @RequestParam(defaultValue = "20") int limit);
}
