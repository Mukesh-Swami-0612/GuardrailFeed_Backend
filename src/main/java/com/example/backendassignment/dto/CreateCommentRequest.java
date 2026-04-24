package com.example.backendassignment.dto;

import lombok.Data;

// request body for adding a comment
@Data
public class CreateCommentRequest {

    // id of user or bot who is commenting
    private Long authorId;

    // tells whether it is USER or BOT
    private String authorType; // "USER" or "BOT"

    // actual comment text
    private String content;

    // used if this is a reply to another comment (can be null)
    private Long parentCommentId; // Optional: for nested comments
}