package com.smashcourt.pos.config;

import com.smashcourt.pos.entity.*;
import com.smashcourt.pos.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedDatabase(
            AppUserRepository userRepo,
            ProductRepository productRepo,
            FacilitySettingsRepository settingsRepo,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (settingsRepo.count() == 0) {
                settingsRepo.save(new FacilitySettingsEntity());
            }

            if (userRepo.count() == 0) {
                var admin = new AppUserEntity();
                admin.setName("Vikram Mehta");
                admin.setEmployeeCode("ADM-001");
                admin.setEmail("vikram.mehta@smashcourt.in");
                admin.setPasswordHash(passwordEncoder.encode("admin123"));
                admin.setRole(UserRole.ADMIN);
                admin.setShiftLabel("Admin • Full Access");

                var emp1 = new AppUserEntity();
                emp1.setName("Arjun Mehta");
                emp1.setEmployeeCode("EMP-104");
                emp1.setEmail("arjun.mehta@smashcourt.in");
                emp1.setPasswordHash(passwordEncoder.encode("1234"));
                emp1.setRole(UserRole.EMPLOYEE);
                emp1.setShiftLabel("Morning Shift • 06:00 AM – 02:00 PM");

                var emp2 = new AppUserEntity();
                emp2.setName("Priya Nair");
                emp2.setEmployeeCode("EMP-107");
                emp2.setEmail("priya.nair@smashcourt.in");
                emp2.setPasswordHash(passwordEncoder.encode("1234"));
                emp2.setRole(UserRole.EMPLOYEE);
                emp2.setShiftLabel("Morning Shift • 06:00 AM – 02:00 PM");

                userRepo.saveAll(List.of(admin, emp1, emp2));
            }

            seedUserIfMissing(userRepo, passwordEncoder,
                    "ADMIN", "ADMIN", "admin@smashcourt.in", "Admin@123",
                    UserRole.ADMIN, "Admin • Full Access");
            seedUserIfMissing(userRepo, passwordEncoder,
                    "User 001", "001", "001@smashcourt.in", "user1@123",
                    UserRole.EMPLOYEE, "Morning Shift • 06:00 AM – 02:00 PM");
            seedUserIfMissing(userRepo, passwordEncoder,
                    "User 002", "002", "002@smashcourt.in", "user1@123",
                    UserRole.EMPLOYEE, "Evening Shift • 02:00 PM – 10:00 PM");

            if (productRepo.count() == 0) {
                productRepo.saveAll(List.of(
                        product("Two Wheeler Parking", ProductCategory.PARKING, 20, 999, true, "two_wheeler"),
                        product("Four Wheeler Parking", ProductCategory.PARKING, 50, 999, true, "directions_car"),
                        product("Water Bottle 500 ml", ProductCategory.BEVERAGES, 20, 8, true, "water_drop"),
                        product("Gatorade 500 ml", ProductCategory.BEVERAGES, 50, 36, true, "local_drink"),
                        product("Energy Drink", ProductCategory.BEVERAGES, 60, 4, true, "bolt"),
                        product("Electrolyte Sachet", ProductCategory.BEVERAGES, 30, 0, false, "sports_bar"),
                        product("Paddle Rental", ProductCategory.EQUIPMENT, 50, 14, true, "sports_tennis"),
                        product("Pickleball Ball", ProductCategory.EQUIPMENT, 80, 22, true, "sports_baseball"),
                        product("Court Towel", ProductCategory.OTHERS, 30, 18, true, "dry_cleaning"),
                        product("Locker Rental", ProductCategory.OTHERS, 40, 12, true, "lock")
                ));
            }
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

    private ProductEntity product(
            String name,
            ProductCategory category,
            int price,
            int stockQty,
            boolean available,
            String iconKey
    ) {
        var p = new ProductEntity();
        p.setName(name);
        p.setCategory(category);
        p.setPrice(price);
        p.setStockQty(stockQty);
        p.setAvailable(available);
        p.setIconKey(iconKey);
        return p;
    }
}
