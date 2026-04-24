package com.example.backendassignment.config;

import com.example.backendassignment.entity.Bot;
import com.example.backendassignment.entity.User;
import com.example.backendassignment.repository.BotRepository;
import com.example.backendassignment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// this class runs automatically when the app starts
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    // used to save and fetch users
    private final UserRepository userRepository;

    // used to save and fetch bots
    private final BotRepository botRepository;

    @Override
    public void run(String... args) {

        // add users only if database is empty
        if (userRepository.count() == 0) {

            // creating some sample users
            User user1 = new User(null, "alice", false);
            User user2 = new User(null, "bob", true);
            User user3 = new User(null, "charlie", false);

            // saving users
            userRepository.save(user1);
            userRepository.save(user2);
            userRepository.save(user3);

            log.info("Initialized 3 test users");
        }

        // add bots only if not already present
        if (botRepository.count() == 0) {

            // creating some sample bots
            Bot bot1 = new Bot(null, "FriendlyBot", "A friendly and helpful bot");
            Bot bot2 = new Bot(null, "TechBot", "Expert in technology discussions");
            Bot bot3 = new Bot(null, "FunBot", "Brings humor to conversations");
            Bot bot4 = new Bot(null, "WiseBot", "Shares wisdom and insights");
            Bot bot5 = new Bot(null, "QuickBot", "Fast responses to questions");

            // saving bots
            botRepository.save(bot1);
            botRepository.save(bot2);
            botRepository.save(bot3);
            botRepository.save(bot4);
            botRepository.save(bot5);

            log.info("Initialized 5 test bots");
        }
    }
}