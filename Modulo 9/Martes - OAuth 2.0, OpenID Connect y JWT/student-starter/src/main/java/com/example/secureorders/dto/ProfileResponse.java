package com.example.secureorders.dto;

import java.util.List;

public record ProfileResponse(String username, String issuer, List<String> audience, List<String> scopes) { }
