package com.securetel.support.service.impl;

import com.securetel.support.dto.response.CustomerResponse;
import com.securetel.support.exception.ResourceNotFoundException;
import com.securetel.support.mapper.SupportMapper;
import com.securetel.support.repository.CustomerRepository;
import com.securetel.support.service.interfaces.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;
    private final SupportMapper mapper;

    @Override
    public CustomerResponse findById(Long customerId) {
        return customerRepository.findById(customerId)
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found."));
    }
}
