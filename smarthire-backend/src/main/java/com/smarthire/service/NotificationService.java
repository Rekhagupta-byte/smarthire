package com.smarthire.service;

import com.smarthire.dto.response.NotificationResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.entity.User;
import com.smarthire.enums.NotificationType;

/**
 * Service contract for creating, emailing, and reading user notifications.
 */
public interface NotificationService {

    void sendNotification(User recipient, NotificationType type, String title, String message);

    PagedResponse<NotificationResponse> getMyNotifications(int page, int size);

    long getUnreadCount();

    NotificationResponse markAsRead(Long notificationId);

    void markAllAsRead();
}
