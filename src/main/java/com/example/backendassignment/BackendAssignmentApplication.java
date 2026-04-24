package com.example.backendassignment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

// main class to start the Spring Boot application
@SpringBootApplication
@EnableScheduling  // enables scheduled tasks (used for notification scheduler)
public class BackendAssignmentApplication {

    public static void main(String[] args) {
        // starts the application
        SpringApplication.run(BackendAssignmentApplication.class, args);
    }
}