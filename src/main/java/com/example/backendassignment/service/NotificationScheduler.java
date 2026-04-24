package com.example.backendassignment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Set;

// service to handle scheduled notification batching
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationScheduler {

    // used to interact with Redis
    private final RedisService redisService;
    
    // runs every few minutes to process pending notifications
    @Scheduled(fixedRateString = "#{${app.redis.notification.sweep-interval-minutes} * 60 * 1000}", initialDelay = 60000)
    public void sweepPendingNotifications() {
        
        log.info("Starting notification sweep...");
        
        // get all Redis keys which have pending notifications
        Set<String> pendingKeys = redisService.getAllPendingNotificationKeys();
        
        // if nothing is there, just return
        if (pendingKeys == null || pendingKeys.isEmpty()) {
            log.info("No pending notifications found");
            return;
        }
        
        // loop through each user's pending notifications
        for (String key : pendingKeys) {
            try {
                // key format: user:{id}:pending_notifs → extract user id
                String userIdStr = key.split(":")[1];
                Long userId = Long.parseLong(userIdStr);
                
                // get all notifications for this user
                List<String> notifications = redisService.getPendingNotifications(userId);
                
                // skip if list is empty
                if (notifications.isEmpty()) {
                    continue;
                }
                
                // take first notification to get bot name
                String firstNotif = notifications.get(0);
                String botName = extractBotName(firstNotif);
                
                int count = notifications.size();
                
                // print summary instead of sending multiple notifications
                if (count == 1) {
                    log.info("Summarized Push Notification: {} interacted with your posts.", botName);
                } else {
                    log.info("Summarized Push Notification: {} and {} others interacted with your posts.", 
                        botName, count - 1);
                }
                
                // clear notifications after processing
                redisService.clearPendingNotifications(userId);
                
            } catch (Exception e) {
                // handle any error so scheduler doesn't stop
                log.error("Error processing pending notifications for key {}: {}", key, e.getMessage());
            }
        }
        
        log.info("Notification sweep completed");
    }
    
    // helper method to get bot name from message
    private String extractBotName(String notification) {
        
        // expected format: "Bot 1 replied to your post"
        if (notification.contains("Bot ")) {
            int start = notification.indexOf("Bot ") + 4;
            int end = notification.indexOf(" ", start);
            
            if (end > start) {
                return "Bot " + notification.substring(start, end);
            }
        }
        
        // fallback if format is different
        return "Bot X";
    }
}