package com.securedocs.config;

import com.securedocs.user.model.Role;
import com.securedocs.user.model.User;
import com.securedocs.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile({"default", "docker", "local"})
public class LabDataInitializer {
    @Bean
    CommandLineRunner seedUsers(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            createIfMissing(users, encoder, "usera", "usera@securedocs.local", "UserA123!", Role.USER);
            createIfMissing(users, encoder, "userb", "userb@securedocs.local", "UserB123!", Role.USER);
            createIfMissing(users, encoder, "admin", "admin@securedocs.local", "Admin123!", Role.ADMIN);
        };
    }

    private void createIfMissing(UserRepository users, PasswordEncoder encoder, String username,
                                 String email, String password, Role role) {
        if (!users.existsByUsername(username)) {
            users.save(new User(username, email, encoder.encode(password), role));
        }
    }
}
