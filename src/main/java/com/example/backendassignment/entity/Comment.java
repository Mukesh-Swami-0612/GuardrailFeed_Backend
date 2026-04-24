package com.example.backendassignment.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// entity for storing comments in database
@Entity
@Table(name = "comments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

    // primary key (auto generated)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // id of post on which comment is made
    @Column(name = "post_id", nullable = false)
    private Long postId;
    
    // used for nested comments (reply to another comment)
    @Column(name = "parent_comment_id")
    private Long parentCommentId;
    
    // id of user or bot who commented
    @Column(name = "author_id", nullable = false)
    private Long authorId;
    
    // tells whether comment is from USER or BOT
    @Column(name = "author_type", nullable = false)
    private String authorType; // "USER" or "BOT"
    
    // actual comment text
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    // depth of comment (used for nested level limit)
    @Column(name = "depth_level", nullable = false)
    private Integer depthLevel = 0;
    
    // time when comment is created
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    // automatically set time before saving in DB
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}