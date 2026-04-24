package com.example.backendassignment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

// this class is used to configure Redis in the project
@Configuration
public class RedisConfig {
    
    // creating RedisTemplate bean to interact with Redis
    @Bean
    public RedisTemplate<String, String> redisTemplate(RedisConnectionFactory connectionFactory) {
        
        // creating new RedisTemplate object
        RedisTemplate<String, String> template = new RedisTemplate<>();
        
        // setting connection factory (connects to Redis server)
        template.setConnectionFactory(connectionFactory);
        
        // using string serializer for keys and values
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        
        // same for hash keys and values
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new StringRedisSerializer());
        
        // return configured RedisTemplate
        return template;
    }
}