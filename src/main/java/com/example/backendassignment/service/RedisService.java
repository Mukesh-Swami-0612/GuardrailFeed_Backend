package com.example.backendassignment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

// service to handle all Redis operations (counters, cooldowns, notifications)
@Service
@RequiredArgsConstructor
public class RedisService {

    // RedisTemplate to interact with Redis
    private final RedisTemplate<String, String> redisTemplate;
    
    
    // increase virality score of a post
    public void incrementViralityScore(Long postId, int points) {
        String key = "post:" + postId + ":virality_score";
        redisTemplate.opsForValue().increment(key, points);  // add points
    }
    
    // get current virality score
    public Long getViralityScore(Long postId) {
        String key = "post:" + postId + ":virality_score";
        String value = redisTemplate.opsForValue().get(key);
        return value != null ? Long.parseLong(value) : 0L;
    }
    
 
    
    // increase bot count (used to limit max 100 bot comments)
    public Long incrementBotCount(Long postId) {
        String key = "post:" + postId + ":bot_count";
        return redisTemplate.opsForValue().increment(key);  // atomic operation
    }
    
    // decrease bot count (used for rollback if something fails)
    public void decrementBotCount(Long postId) {
        String key = "post:" + postId + ":bot_count";
        redisTemplate.opsForValue().decrement(key);
    }
    
    // get current bot count
    public Long getBotCount(Long postId) {
        String key = "post:" + postId + ":bot_count";
        String value = redisTemplate.opsForValue().get(key);
        return value != null ? Long.parseLong(value) : 0L;
    }
    
   
    // set cooldown so same bot can't interact with same user again for some time
    public boolean setCooldown(Long botId, Long humanId, long minutes) {
        String key = "cooldown:bot_" + botId + ":human_" + humanId;
        
        // set only if key doesn't exist (first request allowed)
        Boolean result = redisTemplate.opsForValue().setIfAbsent(key, "1", minutes, TimeUnit.MINUTES);
        
        return result != null && result;
    }
    
    // check if cooldown is active
    public boolean isCooldownActive(Long botId, Long humanId) {
        String key = "cooldown:bot_" + botId + ":human_" + humanId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    
    // add notification to list (used when cooldown is active)
    public void addPendingNotification(Long userId, String message) {
        String key = "user:" + userId + ":pending_notifs";
        redisTemplate.opsForList().rightPush(key, message);  // add message to list
    }
    
    // get all pending notifications for a user
    public List<String> getPendingNotifications(Long userId) {
        String key = "user:" + userId + ":pending_notifs";
        
        Long size = redisTemplate.opsForList().size(key);
        if (size == null || size == 0) return List.of();
        
        return redisTemplate.opsForList().range(key, 0, -1);  // get full list
    }
    
    // clear notifications after processing
    public void clearPendingNotifications(Long userId) {
        String key = "user:" + userId + ":pending_notifs";
        redisTemplate.delete(key);
    }
    
    // set cooldown for notifications (to avoid spamming user)
    public boolean setNotificationCooldown(Long userId, long minutes) {
        String key = "user:" + userId + ":notif_cooldown";
        Boolean result = redisTemplate.opsForValue().setIfAbsent(key, "1", minutes, TimeUnit.MINUTES);
        return result != null && result;
    }
    
    // check if notification cooldown is active
    public boolean isNotificationCooldownActive(Long userId) {
        String key = "user:" + userId + ":notif_cooldown";
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    // get all users who have pending notifications
    public Set<String> getAllPendingNotificationKeys() {
        // KEYS is fine for small project, but in real apps we use SCAN
        return redisTemplate.keys("user:*:pending_notifs");
    }
}