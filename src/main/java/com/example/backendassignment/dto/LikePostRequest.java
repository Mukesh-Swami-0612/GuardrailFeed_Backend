package com.example.backendassignment.dto;

import lombok.Data;

// request body for liking a post
@Data
public class LikePostRequest {

    // id of user who liked the post
    private Long userId;
}