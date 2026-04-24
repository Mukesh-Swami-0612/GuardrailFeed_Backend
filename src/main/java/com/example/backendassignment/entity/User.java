package com.example.backendassignment.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// entity for storing users in database
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    // primary key (auto generated)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // username (must be unique and not null)
    @Column(nullable = false, unique = true)
    private String username;
    
    // tells whether user is premium or not
    @Column(name = "is_premium", nullable = false)
    private Boolean isPremium = false;
}