package com.fooddelivery.notification_service.service;

import com.fooddelivery.notification_service.model.Notification;
import com.fooddelivery.notification_service.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotificationServiceTest {

    private NotificationRepository notificationRepository;
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationRepository = new NotificationRepository();
        notificationService = new NotificationService(notificationRepository);
    }

    @Test
    void sendNotification_savesAndReturnsSentNotification() {
        Notification result = notificationService.sendNotification(
                "user-1", Notification.Channel.EMAIL, "Your order is confirmed");

        assertNotNull(result.getId());
        assertEquals("user-1", result.getRecipientId());
        assertEquals(Notification.Channel.EMAIL, result.getChannel());
        assertEquals(Notification.Status.SENT, result.getStatus());
    }

    @Test
    void getNotification_returnsSavedNotification() {
        Notification sent = notificationService.sendNotification(
                "user-2", Notification.Channel.SMS, "Driver is on the way");

        Notification found = notificationService.getNotification(sent.getId());

        assertNotNull(found);
        assertEquals(sent.getId(), found.getId());
    }

    @Test
    void getNotification_returnsNullForUnknownId() {
        assertNull(notificationService.getNotification("does-not-exist"));
    }

    @Test
    void getNotificationsForUser_returnsOnlyThatUsersNotifications() {
        notificationService.sendNotification("user-3", Notification.Channel.EMAIL, "Message A");
        notificationService.sendNotification("user-3", Notification.Channel.PUSH, "Message B");
        notificationService.sendNotification("user-4", Notification.Channel.EMAIL, "Message C");

        List<Notification> result = notificationService.getNotificationsForUser("user-3");

        assertEquals(2, result.size());
    }

    @Test
    void getNotificationsForUser_returnsEmptyListForUnknownUser() {
        List<Notification> result = notificationService.getNotificationsForUser("nobody");

        assertTrue(result.isEmpty());
    }
}
