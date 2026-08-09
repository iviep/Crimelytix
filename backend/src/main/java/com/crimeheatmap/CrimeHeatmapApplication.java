
package com.crimeheatmap;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.crimeheatmap.model.User;
import com.crimeheatmap.model.Report;
import com.crimeheatmap.repository.UserRepository;
import com.crimeheatmap.repository.ReportRepository;

import java.time.LocalDateTime;

@SpringBootApplication
public class CrimeHeatmapApplication {

    public static void main(String[] args) {
        SpringApplication.run(CrimeHeatmapApplication.class, args);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Seed an admin user and some dummy crimes
    @Bean
    public CommandLineRunner dataSeeder(UserRepository userRepo, ReportRepository reportRepo, PasswordEncoder encoder) {
        return args -> {
            if (userRepo.findByEmail("admin@example.com").isEmpty()) {
                User admin = new User();
                admin.setEmail("admin@example.com");
                admin.setPassword(encoder.encode("Admin@123"));
                admin.setRole("ADMIN");
                userRepo.save(admin);
            }
            if (userRepo.findByEmail("user@example.com").isEmpty()) {
                User user = new User();
                user.setEmail("user@example.com");
                user.setPassword(encoder.encode("User@123"));
                user.setRole("USER");
                userRepo.save(user);
            }

            if (reportRepo.count() == 0) {
                // Add dummy crimes (severity: LOW, MEDIUM, HIGH)
                reportRepo.save(new Report("Pickpocketing near market", "A low-severity theft", 19.075983, 72.877655, "LOW", "APPROVED", LocalDateTime.now(), null));
                reportRepo.save(new Report("Assault reported", "Two people fighting - moderate", 28.613939, 77.209021, "MEDIUM", "APPROVED", LocalDateTime.now(), null));
                reportRepo.save(new Report("Robbery hotspot", "Multiple robberies reported", 12.971599, 77.594566, "HIGH", "APPROVED", LocalDateTime.now(), null));
            }
        };
    }
}
