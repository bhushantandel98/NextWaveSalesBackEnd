package com.smashcourt.pos.config;

import com.smashcourt.pos.entity.*;
import com.smashcourt.pos.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedDatabase(
            AppUserRepository userRepo,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            seedUserIfMissing(userRepo, passwordEncoder,
                    "ADMIN", "ADMIN", "admin@smashcourt.in", "Admin@123",
                    UserRole.ADMIN, "Admin • Full Access");
            seedUserIfMissing(userRepo, passwordEncoder,
                    "User 001", "001", "001@smashcourt.in", "user1@123",
                    UserRole.EMPLOYEE, "Morning Shift • 06:00 AM – 02:00 PM");
            seedUserIfMissing(userRepo, passwordEncoder,
                    "User 002", "002", "002@smashcourt.in", "user1@123",
                    UserRole.EMPLOYEE, "Evening Shift • 02:00 PM – 10:00 PM");
        };
    }

    private void seedUserIfMissing(
            AppUserRepository userRepo,
            PasswordEncoder passwordEncoder,
            String name,
            String employeeCode,
            String email,
            String rawPassword,
            UserRole role,
            String shiftLabel
    ) {
        if (userRepo.findByEmailIgnoreCaseOrEmployeeCodeIgnoreCase(email, employeeCode).isPresent()) {
            return;
        }
        var user = new AppUserEntity();
        user.setName(name);
        user.setEmployeeCode(employeeCode);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setShiftLabel(shiftLabel);
        userRepo.save(user);
    }
}
