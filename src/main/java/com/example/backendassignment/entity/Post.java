package com.example.backendassignment.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// entity for storing posts in database
@Entity
@Table(name = "posts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Post {

    // primary key (auto generated)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // id of user or bot who created the post
    @Column(name = "author_id", nullable = false)
    private Long authorId;
    
    // tells whether author is USER or BOT
    @Column(name = "author_type", nullable = false)
    private String authorType; // "USER" or "BOT"
    
    // actual post content
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    // time when post is created
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    // set current time automatically before saving
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}