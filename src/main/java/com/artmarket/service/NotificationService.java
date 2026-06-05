package com.artmarket.service;

import com.artmarket.dto.response.NotificationResponse;
import com.artmarket.entity.NotificationType;
import com.artmarket.entity.User;

import java.util.List;

public interface NotificationService {
    void create(User recipient, NotificationType type, String message, String link);
    List<NotificationResponse> getMyNotifications(String email);
    long countUnread(String email);
    void markRead(String email, Long notificationId);
    void markAllRead(String email);
}
