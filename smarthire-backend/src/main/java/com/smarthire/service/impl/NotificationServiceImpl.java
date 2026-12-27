package com.smarthire.service.impl;

import com.smarthire.dto.response.NotificationResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.entity.Notification;
import com.smarthire.entity.User;
import com.smarthire.enums.NotificationType;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.exception.UnauthorizedOperationException;
import com.smarthire.mapper.NotificationMapper;
import com.smarthire.repository.NotificationRepository;
import com.smarthire.service.EmailService;
import com.smarthire.service.NotificationService;
import com.smarthire.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages persisted in-app notifications and coordinates SMTP email delivery.
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    private final NotificationMapper notificationMapper;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            EmailService emailService,
            NotificationMapper notificationMapper) {
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
        this.notificationMapper = notificationMapper;
    }

    @Override
    @Transactional
    public void sendNotification(User recipient, NotificationType type, String title, String message) {
        boolean emailSent = emailService.sendEmail(recipient.getEmail(), "SmartHire: " + title, message);
        Notification notification = new Notification(recipient, type, title, message, emailSent);
        notificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<NotificationResponse> getMyNotifications(int page, int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<NotificationResponse> notifications = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size))
                .map(notificationMapper::toResponse);
        return PagedResponse.from(notifications);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        Long userId = SecurityUtils.getCurrentUserId();
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long notificationId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));

        if (!notification.getUser().getId().equals(userId)) {
            throw new UnauthorizedOperationException("You cannot modify another user's notification");
        }

        notification.setRead(true);
        return notificationMapper.toResponse(notificationRepository.save(notification));
    }

    @Override
    @Transactional
    public void markAllAsRead() {
        Long userId = SecurityUtils.getCurrentUserId();
        notificationRepository.markAllReadByUserId(userId);
    }
}
