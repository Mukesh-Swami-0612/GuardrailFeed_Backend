package com.example.backendassignment.dto;

import lombok.Data;

// request body for creating a new post
@Data
public class CreatePostRequest {

    // id of user or bot who is creating the post
    private Long authorId;

    // tells whether author is USER or BOT
    private String authorType; // "USER" or "BOT"

    // content of the post
    private String content;
}