package com.example.backendassignment.controller;

import com.example.backendassignment.dto.CreateCommentRequest;
import com.example.backendassignment.dto.CreatePostRequest;
import com.example.backendassignment.dto.LikePostRequest;
import com.example.backendassignment.entity.Comment;
import com.example.backendassignment.entity.Post;
import com.example.backendassignment.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

// handles all post-related APIs
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    // calling service layer for business logic
    private final PostService postService;
    
    // health check endpoint
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Backend Assignment API");
        return ResponseEntity.ok(response);
    }
    
    // API to create a new post
    @PostMapping
    public ResponseEntity<Post> createPost(@RequestBody CreatePostRequest request) {
        
        // send request to service to create post
        Post post = postService.createPost(request);
        
        // return created post with status 201
        return ResponseEntity.status(HttpStatus.CREATED).body(post);
    }
    
    // API to add comment on a post (can be user or bot)
    @PostMapping("/{postId}/comments")
    public ResponseEntity<Comment> addComment(
            @PathVariable Long postId,
            @RequestBody CreateCommentRequest request) {
        
        // call service to add comment
        Comment comment = postService.addComment(postId, request);
        
        // return saved comment
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }
    
    // API to like a post
    @PostMapping("/{postId}/like")
    public ResponseEntity<String> likePost(
            @PathVariable Long postId,
            @RequestBody LikePostRequest request) {
        
        // call service to handle like logic
        postService.likePost(postId, request.getUserId());
        
        // return simple success message
        return ResponseEntity.ok("Post liked successfully");
    }
}