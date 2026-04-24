package com.example.backendassignment.repository;

import com.example.backendassignment.entity.Bot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// repository to perform DB operations for Bot entity
@Repository
public interface BotRepository extends JpaRepository<Bot, Long> {
    
    // JpaRepository already provides basic methods like save, findById, delete, etc.
}