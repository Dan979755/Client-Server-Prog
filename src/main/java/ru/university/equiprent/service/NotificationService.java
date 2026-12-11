package ru.university.equiprent.service;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.NotificationEvent;

/**
 * Хранит последние уведомления в памяти (для GET /api/notifications) и пишет их в лог.
 * В реальном времени уведомления отдаёт NotificationSseController.
 */
@Slf4j
@Service
public class NotificationService {
    private static final int MAX_SIZE = 100;
    private final Deque<NotificationEvent> recent = new ConcurrentLinkedDeque<>();

    @EventListener
    public void onNotification(NotificationEvent event) {
        log.info("Уведомление [{}] автобус={}: {}", event.type(),
                event.busId() == null ? "-" : event.busId(), event.message());
        recent.addFirst(event);
        while (recent.size() > MAX_SIZE) {
            recent.pollLast();
        }
    }

    public List<NotificationEvent> getRecent(Long busId, int limit) {
        List<NotificationEvent> result = new ArrayList<>();
        for (NotificationEvent event : recent) {
            if (busId == null || busId.equals(event.busId())) {
                result.add(event);
            }
            if (result.size() >= limit) {
                break;
            }
        }
        return result;
    }
}
