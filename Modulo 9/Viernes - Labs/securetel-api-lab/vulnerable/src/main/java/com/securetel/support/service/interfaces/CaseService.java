package com.securetel.support.service.interfaces;

import com.securetel.support.dto.request.CreateCaseRequest;
import com.securetel.support.dto.response.CaseResponse;
import java.util.List;

public interface CaseService {
    CaseResponse findById(Long caseId);
    List<CaseResponse> findMyCases();
    CaseResponse create(CreateCaseRequest request);
}
