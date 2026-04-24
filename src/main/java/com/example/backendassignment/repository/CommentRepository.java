package com.example.backendassignment.repository;

import com.example.backendassignment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

// repository for comment table (handles DB operations)
@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    // find comment by id (returns Optional if not found)
    Optional<Comment> findById(Long id);
}