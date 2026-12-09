package com.fooddelivery.notification_service.repository;

import com.fooddelivery.notification_service.model.Notification;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class NotificationRepository {

    private final Map<String, Notification> notifications = new ConcurrentHashMap<>();

    public Notification save(Notification notification) {
        notifications.put(notification.getId(), notification);
        return notification;
    }

    public Notification findById(String id) {
        return notifications.get(id);
    }

    public List<Notification> findByRecipientId(String recipientId) {
        return notifications.values().stream()
                .filter(n -> n.getRecipientId().equals(recipientId))
                .collect(Collectors.toList());
    }

    public List<Notification> findAll() {
        return new ArrayList<>(notifications.values());
    }
}
