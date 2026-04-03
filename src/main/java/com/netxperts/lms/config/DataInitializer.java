package com.netxperts.lms.config;

import com.netxperts.lms.model.User;
import com.netxperts.lms.repository.UserRepository;
import com.netxperts.lms.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserService userService;

    public DataInitializer(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        // Create default admin if not exists
        if (!userRepository.existsByUsername("admin")) {
            userService.createAdmin(
                "admin",
                "pmauyooran@gmail.com",
                "admin123",  // Change this password in production!
                "Admin User"
            );
            System.out.println("Default admin user created:");
            System.out.println("Username: admin");
            System.out.println("Password: admin123");
            System.out.println("Please change the password after first login!");
        }
    }
}
