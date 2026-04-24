package com.example.backendassignment.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// entity for bot table in database
@Entity
@Table(name = "bots")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bot {

    // primary key (auto generated)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // bot name (cannot be null)
    @Column(nullable = false)
    private String name;
    
    // description of bot behavior/personality
    @Column(name = "persona_description", columnDefinition = "TEXT")
    private String personaDescription;
}