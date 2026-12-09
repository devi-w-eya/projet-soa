package com.fooddelivery.notification_service.service;

import com.fooddelivery.notification_service.model.Notification;
import com.fooddelivery.notification_service.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Autowired
    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification sendNotification(String recipientId, Notification.Channel channel, String message) {
        Notification notification = new Notification(
                UUID.randomUUID().toString(),
                recipientId,
                channel,
                message,
                Notification.Status.SENT,
                LocalDateTime.now()
        );

        // Stub "sending": per the team's spec, a console log stands in for a
        // real email/SMS/push provider integration for this project.
        System.out.println("[" + channel + "] Notification to " + recipientId + ": " + message);

        return notificationRepository.save(notification);
    }

    public Notification getNotification(String id) {
        return notificationRepository.findById(id);
    }

    public List<Notification> getNotificationsForUser(String recipientId) {
        return notificationRepository.findByRecipientId(recipientId);
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }
}
