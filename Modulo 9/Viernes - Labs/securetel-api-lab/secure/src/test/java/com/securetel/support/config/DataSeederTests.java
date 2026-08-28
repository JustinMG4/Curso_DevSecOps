package com.securetel.support.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.securetel.support.entity.Role;
import com.securetel.support.entity.User;
import com.securetel.support.repository.CustomerRepository;
import com.securetel.support.repository.SimSwapRequestRepository;
import com.securetel.support.repository.SupportCaseRepository;
import com.securetel.support.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class DataSeederTests {
    @Test
    void shouldRepairDocumentedUsersWhenDatabaseAlreadyContainsUsers() throws Exception {
        UserRepository users = mock(UserRepository.class);
        CustomerRepository customers = mock(CustomerRepository.class);
        SupportCaseRepository cases = mock(SupportCaseRepository.class);
        SimSwapRequestRepository simSwaps = mock(SimSwapRequestRepository.class);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
        List<User> savedUsers = new ArrayList<>();

        when(users.findByUsername("agent01")).thenReturn(Optional.of(existingUser(10L, "agent01", Role.ROLE_AGENT)));
        when(users.findByUsername("agent02")).thenReturn(Optional.of(existingUser(20L, "agent02", Role.ROLE_AGENT)));
        when(users.findByUsername("supervisor01")).thenReturn(Optional.of(existingUser(30L, "supervisor01", Role.ROLE_SUPERVISOR)));
        when(users.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            savedUsers.add(user);
            return user;
        });
        when(customers.count()).thenReturn(1L);

        CommandLineRunner runner = new DataSeeder().seedData(users, customers, cases, simSwaps, encoder);
        runner.run();

        assertThat(savedUsers).hasSize(3);
        assertThat(savedUsers).anySatisfy(user -> {
            assertThat(user.getId()).isEqualTo(10L);
            assertThat(user.getUsername()).isEqualTo("agent01");
            assertThat(encoder.matches("Agent123!", user.getPassword())).isTrue();
            assertThat(user.isEnabled()).isTrue();
        });
        assertThat(savedUsers).anySatisfy(user -> {
            assertThat(user.getId()).isEqualTo(20L);
            assertThat(user.getUsername()).isEqualTo("agent02");
            assertThat(encoder.matches("Agent123!", user.getPassword())).isTrue();
        });
        assertThat(savedUsers).anySatisfy(user -> {
            assertThat(user.getId()).isEqualTo(30L);
            assertThat(user.getUsername()).isEqualTo("supervisor01");
            assertThat(encoder.matches("Supervisor123!", user.getPassword())).isTrue();
        });
    }

    private User existingUser(Long id, String username, Role role) {
        return User.builder()
                .id(id)
                .username(username)
                .password("wrong-hash")
                .role(role)
                .enabled(false)
                .accountNonLocked(false)
                .accountNonExpired(false)
                .credentialsNonExpired(false)
                .build();
    }
}
