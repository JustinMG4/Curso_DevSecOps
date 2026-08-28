package com.securetel.support.service.interfaces;

import com.securetel.support.dto.response.CustomerResponse;

public interface CustomerService {
    CustomerResponse findById(Long customerId);
}
