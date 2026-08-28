package com.securetel.support.config;

import com.securetel.support.entity.CaseStatus;
import com.securetel.support.entity.Customer;
import com.securetel.support.entity.Role;
import com.securetel.support.entity.SimSwapRequest;
import com.securetel.support.entity.SimSwapStatus;
import com.securetel.support.entity.SupportCase;
import com.securetel.support.entity.User;
import com.securetel.support.repository.CustomerRepository;
import com.securetel.support.repository.SimSwapRequestRepository;
import com.securetel.support.repository.SupportCaseRepository;
import com.securetel.support.repository.UserRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {
    @Bean
    CommandLineRunner seedData(UserRepository users, CustomerRepository customers, SupportCaseRepository cases, SimSwapRequestRepository simSwaps, PasswordEncoder encoder) {
        return args -> {
            User agent01 = seedUser(users, 1L, "agent01", "Agent123!", Role.ROLE_AGENT, encoder);
            User agent02 = seedUser(users, 2L, "agent02", "Agent123!", Role.ROLE_AGENT, encoder);
            User supervisor = seedUser(users, 3L, "supervisor01", "Supervisor123!", Role.ROLE_SUPERVISOR, encoder);

            if (customers.count() > 0 || cases.count() > 0 || simSwaps.count() > 0) {
                return;
            }
            Customer c1 = Customer.builder().id(1L).name("Ana Torres").document("CC-1001").phoneNumber("3001110001").build();
            Customer c2 = Customer.builder().id(2L).name("Bruno Rojas").document("CC-1002").phoneNumber("3001110002").build();
            Customer c3 = Customer.builder().id(3L).name("Carla Diaz").document("CC-1003").phoneNumber("3001110003").build();
            Customer c4 = Customer.builder().id(4L).name("Diego Luna").document("CC-1004").phoneNumber("3001110004").build();
            customers.save(c1);
            customers.save(c2);
            customers.save(c3);
            customers.save(c4);

            SupportCase case101 = supportCase(101L, c1, agent01, "Customer reports intermittent connectivity.");
            SupportCase case102 = supportCase(102L, c2, agent02, "Customer reports lost phone and requests account review.");
            SupportCase case103 = supportCase(103L, c3, agent01, "Customer needs billing clarification for roaming charges.");
            SupportCase case104 = supportCase(104L, c4, agent02, "Customer reports failed SIM activation.");
            cases.save(case101);
            cases.save(case102);
            cases.save(case103);
            cases.save(case104);

            simSwaps.save(SimSwapRequest.builder().id(501L).customer(c1).supportCase(case101).createdBy(agent01).status(SimSwapStatus.PENDING).createdAt(Instant.now()).build());
            simSwaps.save(SimSwapRequest.builder().id(502L).customer(c2).supportCase(case102).createdBy(agent02).status(SimSwapStatus.PENDING).createdAt(Instant.now()).build());
        };
    }

    private User seedUser(UserRepository users, Long id, String username, String password, Role role, PasswordEncoder encoder) {
        Long userId = users.findByUsername(username).map(User::getId).orElse(id);
        User user = user(userId, username, password, role, encoder);
        return users.save(user);
    }

    private User user(Long id, String username, String password, Role role, PasswordEncoder encoder) {
        return User.builder()
                .id(id)
                .username(username)
                .password(encoder.encode(password))
                .role(role)
                .enabled(true)
                .accountNonLocked(true)
                .accountNonExpired(true)
                .credentialsNonExpired(true)
                .build();
    }

    private SupportCase supportCase(Long id, Customer customer, User agent, String description) {
        return SupportCase.builder()
                .id(id)
                .customer(customer)
                .assignedAgent(agent)
                .description(description)
                .status(CaseStatus.OPEN)
                .createdAt(Instant.now())
                .build();
    }
}
