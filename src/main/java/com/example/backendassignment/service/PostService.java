package com.example.backendassignment.service;

import com.example.backendassignment.dto.CreateCommentRequest;
import com.example.backendassignment.dto.CreatePostRequest;
import com.example.backendassignment.entity.Comment;
import com.example.backendassignment.entity.Post;
import com.example.backendassignment.entity.User;
import com.example.backendassignment.repository.CommentRepository;
import com.example.backendassignment.repository.PostRepository;
import com.example.backendassignment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional  // all methods run in transaction (auto rollback if error)
public class PostService {

    // repositories for DB operations
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    // services for Redis and notifications
    private final RedisService redisService;
    private final NotificationService notificationService;
    
    // points for virality score
    @Value("${app.redis.virality.bot-reply-points}")
    private int botReplyPoints;  // +1
    
    @Value("${app.redis.virality.human-like-points}")
    private int humanLikePoints;  // +20
    
    @Value("${app.redis.virality.human-comment-points}")
    private int humanCommentPoints;  // +50
    
    // limits (guardrails)
    @Value("${app.redis.caps.horizontal-limit}")
    private int horizontalLimit;  // max 100 bot comments
    
    @Value("${app.redis.caps.vertical-limit}")
    private int verticalLimit;  // max depth 20
    
    @Value("${app.redis.caps.cooldown-minutes}")
    private long cooldownMinutes;  // 10 minutes
    
    // create a new post
    public Post createPost(CreatePostRequest request) {
        // validate input
        if (request.getAuthorId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Author ID is required");
        }
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Content cannot be empty");
        }
        if (!"USER".equals(request.getAuthorType()) && !"BOT".equals(request.getAuthorType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Author type must be USER or BOT");
        }
        
        Post post = new Post();
        post.setAuthorId(request.getAuthorId());
        post.setAuthorType(request.getAuthorType());
        post.setContent(request.getContent());
        return postRepository.save(post);
    }
    
    // like a post
    public void likePost(Long postId, Long userId) {
        
        // validate input
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User ID is required");
        }

        // check if post exists
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
        
        // increase virality score for like (+20)
        redisService.incrementViralityScore(postId, humanLikePoints);
        
        // send simple notification (no batching for likes)
        if ("USER".equals(post.getAuthorType())) {
            log.info("Push Notification Sent to User {}: User {} liked your post", 
                post.getAuthorId(), userId);
        }
    }
    
    // add comment (user or bot)
    public Comment addComment(Long postId, CreateCommentRequest request) {
        
        // validate input
        if (request.getAuthorId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Author ID is required");
        }
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Content cannot be empty");
        }
        if (!"USER".equals(request.getAuthorType()) && !"BOT".equals(request.getAuthorType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Author type must be USER or BOT");
        }

        // check if post exists
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
        
        int depthLevel = 0;
        Long parentCommentId = request.getParentCommentId();
        Comment parentComment = null;
        
        // if replying to another comment → calculate depth
        if (parentCommentId != null) {
            parentComment = commentRepository.findById(parentCommentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parent comment not found"));
            depthLevel = parentComment.getDepthLevel() + 1;
        }
        
        // find who should get notification
        Long targetUserId;
        String targetUserType;
        
        if (parentComment != null) {
            // reply to comment → notify comment author
            targetUserId = parentComment.getAuthorId();
            targetUserType = parentComment.getAuthorType();
        } else {
            // reply to post → notify post author
            targetUserId = post.getAuthorId();
            targetUserType = post.getAuthorType();
        }
        
        // BOT COMMENT LOGIC (has all guardrails)
        if ("BOT".equals(request.getAuthorType())) {

            // check depth limit (max 20)
            if (depthLevel > verticalLimit) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                    "Maximum comment depth of " + verticalLimit + " levels reached");
            }
            
            // check cooldown (bot should not spam same user)
            if ("USER".equals(targetUserType)) {
                if (redisService.isCooldownActive(request.getAuthorId(), targetUserId)) {
                    throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, 
                        "Bot is in cooldown period. Please wait " + cooldownMinutes + " minutes between interactions with the same user");
                }
            }
            
            // increase bot count (atomic in Redis)
            Long currentBotCount = redisService.incrementBotCount(postId);
            
            // check if more than 100 bot comments
            if (currentBotCount > horizontalLimit) {
                // rollback if exceeded
                redisService.decrementBotCount(postId);
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, 
                    "Maximum of " + horizontalLimit + " bot comments per post reached");
            }
            
            try {
                // create comment object
                Comment comment = new Comment();
                comment.setPostId(postId);
                comment.setParentCommentId(parentCommentId);
                comment.setAuthorId(request.getAuthorId());
                comment.setAuthorType(request.getAuthorType());
                comment.setContent(request.getContent());
                comment.setDepthLevel(depthLevel);
                
                // save in DB
                Comment savedComment = commentRepository.save(comment);
                
                // set cooldown after successful save
                if ("USER".equals(targetUserType)) {
                    redisService.setCooldown(request.getAuthorId(), targetUserId, cooldownMinutes);
                }
                
                // bot reply → +1 score
                redisService.incrementViralityScore(postId, botReplyPoints);
                
                // send notification
                if ("USER".equals(targetUserType)) {
                    notificationService.handleBotInteraction(targetUserId, 
                        "Bot " + request.getAuthorId() + " replied to your " + 
                        (parentComment != null ? "comment" : "post"));
                }
                
                return savedComment;
                
            } catch (Exception e) {
                // if DB save fails → rollback Redis count
                redisService.decrementBotCount(postId);
                throw e;
            }
        } 
        else {
            // HUMAN COMMENT LOGIC
            
            // add +50 score
            redisService.incrementViralityScore(postId, humanCommentPoints);
            
            // save comment
            Comment comment = new Comment();
            comment.setPostId(postId);
            comment.setParentCommentId(parentCommentId);
            comment.setAuthorId(request.getAuthorId());
            comment.setAuthorType(request.getAuthorType());
            comment.setContent(request.getContent());
            comment.setDepthLevel(depthLevel);
            
            return commentRepository.save(comment);
        }
    }
}