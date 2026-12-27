package com.smarthire.mapper;

import com.smarthire.dto.response.NotificationResponse;
import com.smarthire.entity.Notification;
import org.springframework.stereotype.Component;

/**
 * Maps Notification entities into NotificationResponse DTOs.
 */
@Component
public class NotificationMapper {

    public NotificationResponse toResponse(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setType(notification.getType());
        response.setTitle(notification.getTitle());
        response.setMessage(notification.getMessage());
        response.setRead(notification.isRead());
        response.setEmailSent(notification.isEmailSent());
        response.setCreatedAt(notification.getCreatedAt());
        return response;
    }
}
