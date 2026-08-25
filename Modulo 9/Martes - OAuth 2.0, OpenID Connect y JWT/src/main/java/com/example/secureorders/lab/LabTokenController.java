package com.example.secureorders.lab;

import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("lab")
@RequestMapping("/__lab/tokens")
public class LabTokenController {
    private final LabTokenService labTokenService;

    public LabTokenController(LabTokenService labTokenService) {
        this.labTokenService = labTokenService;
    }

    @GetMapping
    public Map<String, String> tokens() {
        // SOLO LABORATORIO - NO PRODUCCIÓN
        return labTokenService.allTokens();
    }
}
