package com.devsecops.apisecuritylab.user;

import com.devsecops.apisecuritylab.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public LabUser findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Resource not found"));
    }

    public LabUser findByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("Resource not found"));
    }
}
