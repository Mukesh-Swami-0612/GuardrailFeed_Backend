package com.example.backendassignment.repository;

import com.example.backendassignment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// repository for user table (handles DB operations)
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // JpaRepository already provides basic methods like save, findById, delete, etc.
}