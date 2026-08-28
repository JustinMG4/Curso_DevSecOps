package com.securetel.support.mapper;

import com.securetel.support.dto.response.CaseResponse;
import com.securetel.support.dto.response.CustomerResponse;
import com.securetel.support.dto.response.SimSwapResponse;
import com.securetel.support.entity.Customer;
import com.securetel.support.entity.SimSwapRequest;
import com.securetel.support.entity.SupportCase;
import org.springframework.stereotype.Component;

@Component
public class SupportMapper {
    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getName(), customer.getDocument(), customer.getPhoneNumber());
    }

    public CaseResponse toResponse(SupportCase supportCase) {
        return new CaseResponse(
                supportCase.getId(),
                supportCase.getCustomer().getId(),
                supportCase.getCustomer().getName(),
                supportCase.getAssignedAgent().getId(),
                supportCase.getAssignedAgent().getUsername(),
                supportCase.getDescription(),
                supportCase.getStatus().name(),
                supportCase.getCreatedAt()
        );
    }

    public SimSwapResponse toResponse(SimSwapRequest request) {
        return new SimSwapResponse(
                request.getId(),
                request.getCustomer().getId(),
                request.getSupportCase().getId(),
                request.getCreatedBy().getUsername(),
                request.getApprovedBy() == null ? null : request.getApprovedBy().getUsername(),
                request.getStatus().name(),
                request.getCreatedAt(),
                request.getApprovedAt()
        );
    }
}
