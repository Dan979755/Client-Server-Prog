package ru.university.equiprent.controller;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.context.event.EventListener;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.api.NotificationApi;
import ru.university.equiprent.dto.NotificationEvent;
import ru.university.equiprent.dto.ReportComplitedEvent;
import ru.university.equiprent.service.NotificationService;

@Slf4j
@RequiredArgsConstructor
@RestController
public class NotificationSseController implements NotificationApi {
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private final NotificationService notificationService;

    @PreAuthorize("hasAuthority('CABIN:READ')")
    public SseEmitter stream() {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);
        log.info("Новый подписчик SSE-ленты, всего {}", emitters.size());

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError((e) -> emitters.remove(emitter));

        return emitter;
    }

    @PreAuthorize("hasAuthority('CABIN:READ')")
    public List<NotificationEvent> recent(Long busId, int limit) {
        return notificationService.getRecent(busId, Math.min(Math.max(limit, 1), 100));
    }

    @EventListener
    public void onNotification(NotificationEvent event) {
        send(null, "notification", event);
    }

    @EventListener
    public void onReportCompleted(ReportComplitedEvent event) {
        send(event.reportId(), "report-ready", event);
    }

    private void send(String id, String name, Object data) {
        for (SseEmitter emitter : emitters) {
            try {
                SseEmitter.SseEventBuilder builder = SseEmitter.event().name(name).data(data);
                if (id != null) {
                    builder.id(id);
                }
                emitter.send(builder);
            } catch (Exception e) {
                emitters.remove(emitter);
            }
        }
    }
}
