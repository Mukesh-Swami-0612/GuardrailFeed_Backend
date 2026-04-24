package com.example.backendassignment.repository;

import com.example.backendassignment.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// repository for post table (used for DB operations)
@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    
    // JpaRepository already gives methods like save, findById, delete, etc.
}