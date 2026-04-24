package com.example.backendassignment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    private final RedisService redisService;
    
    @Value("${app.redis.notification.cooldown-minutes}")
    private long notificationCooldownMinutes;
    
    public void handleBotInteraction(Long userId, String message) {
        // Check if user has received a notification in the last 15 minutes
        if (redisService.isNotificationCooldownActive(userId)) {
            // Add to pending notifications
            redisService.addPendingNotification(userId, message);
            log.info("Added to pending notifications for user {}: {}", userId, message);
        } else {
            // Send immediate notification
            log.info("Push Notification Sent to User {}: {}", userId, message);
            // Set cooldown
            redisService.setNotificationCooldown(userId, notificationCooldownMinutes);
        }
    }
}
