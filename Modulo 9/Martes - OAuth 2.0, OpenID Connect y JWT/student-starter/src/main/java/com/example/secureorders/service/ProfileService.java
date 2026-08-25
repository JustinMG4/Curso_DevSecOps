package com.example.secureorders.service;

import com.example.secureorders.dto.ProfileResponse;
import java.util.Arrays;
import java.util.List;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class ProfileService {
    public ProfileResponse buildProfile(Jwt jwt) {
        String scope = jwt.getClaimAsString("scope");
        List<String> scopes = scope == null || scope.isBlank() ? List.of() : Arrays.asList(scope.split(" "));
        return new ProfileResponse(jwt.getSubject(), jwt.getIssuer().toString(), jwt.getAudience(), scopes);
    }
}
