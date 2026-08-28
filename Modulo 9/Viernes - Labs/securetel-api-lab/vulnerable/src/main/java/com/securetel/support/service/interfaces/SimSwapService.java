package com.securetel.support.service.interfaces;

import com.securetel.support.dto.request.CreateSimSwapRequest;
import com.securetel.support.dto.response.SimSwapResponse;

public interface SimSwapService {
    SimSwapResponse create(CreateSimSwapRequest request);
    SimSwapResponse findById(Long id);
    SimSwapResponse approve(Long id, String idempotencyKey);
}
