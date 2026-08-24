package com.devsecops.apisecuritylab.config;

import com.devsecops.apisecuritylab.document.Document;
import com.devsecops.apisecuritylab.document.DocumentRepository;
import com.devsecops.apisecuritylab.order.CustomerOrder;
import com.devsecops.apisecuritylab.order.OrderRepository;
import com.devsecops.apisecuritylab.user.LabUser;
import com.devsecops.apisecuritylab.user.UserRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedData(UserRepository userRepository, OrderRepository orderRepository, DocumentRepository documentRepository) {
        return args -> {
            documentRepository.deleteAll();
            orderRepository.deleteAll();
            userRepository.deleteAll();

            userRepository.save(new LabUser(1001L, "alice", "{lab}alice123", "alice@example.local", "+57 300 100 1001", "USER", 82, "Training-only risk note for Alice"));
            userRepository.save(new LabUser(1002L, "bob", "{lab}bob123", "bob@example.local", "+57 300 100 1002", "USER", 35, "Training-only risk note for Bob"));
            userRepository.save(new LabUser(9001L, "admin", "{lab}admin123", "admin@example.local", "+57 300 900 9001", "ADMIN", 10, "Training-only administrator note"));

            orderRepository.save(new CustomerOrder(10L, 1001L, "Laptop", new BigDecimal("1250.00"), "PAID", "Calle Alice 10"));
            orderRepository.save(new CustomerOrder(11L, 1002L, "Smartphone", new BigDecimal("650.00"), "PAID", "Calle Bob 11"));
            orderRepository.save(new CustomerOrder(12L, 1001L, "Keyboard", new BigDecimal("95.00"), "SHIPPED", "Calle Alice 12"));
            orderRepository.save(new CustomerOrder(13L, 1002L, "Monitor", new BigDecimal("410.00"), "CREATED", "Calle Bob 13"));

            documentRepository.save(new Document(501L, 1001L, "alice-contract.pdf", "CONTRACT", "Private contract for Alice"));
            documentRepository.save(new Document(502L, 1002L, "bob-id-scan.pdf", "IDENTITY", "Private identity document for Bob"));
            documentRepository.save(new Document(503L, 1001L, "alice-invoice.pdf", "INVOICE", "Private invoice for Alice"));
        };
    }
}
