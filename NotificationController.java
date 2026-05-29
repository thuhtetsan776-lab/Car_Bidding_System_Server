package controllers;

import models.Notification;
import services.NotificationService;

import java.time.LocalDateTime;
import java.util.List;

public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Send a new notification
    public String sendNotification(String userId, String message) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setMessage(message);
        notification.setCreatedAt(LocalDateTime.now()); // ✅ matches schema
        notification.setStatus("UNREAD");

        boolean success = notificationService.sendNotification(notification);
        return success ? "SUCCESS: Notification sent to user " + userId
                       : "ERROR: Failed to send notification.";
    }

    // Get all notifications for a specific user
    public List<Notification> getNotificationsForUser(String userId) {
        return notificationService.getNotificationsForUser(userId);
    }

    // Get all notifications (admin view)
    public List<Notification> getAllNotifications() {
        return notificationService.getAllNotifications();
    }

    // Mark a notification as read
    public String markNotificationAsRead(String notificationId) {
        boolean success = notificationService.markNotificationAsRead(notificationId);
        return success ? "SUCCESS: Notification marked as read."
                       : "ERROR: Notification not found.";
    }

    // Delete a notification (admin cleanup)
    public String deleteNotification(String notificationId) {
        boolean deleted = notificationService.deleteNotification(notificationId);
        return deleted ? "SUCCESS: Notification deleted."
                       : "ERROR: Notification not found.";
    }
}
