package com.securedocs.secret;

import com.securedocs.config.AppProperties;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class VaultSecretService {
    private final AppProperties properties;
    private final RestClient restClient;
    private final Map<String, String> cache = new ConcurrentHashMap<>();

    public VaultSecretService(AppProperties properties, RestClient.Builder builder) {
        this.properties = properties;
        this.restClient = builder.baseUrl(properties.vault().uri()).build();
    }

    public String get(String secretName, String key) {
        return cache.computeIfAbsent(secretName + ":" + key, ignored -> fetch(secretName, key));
    }

    @SuppressWarnings("unchecked")
    private String fetch(String secretName, String key) {
        Map<String, Object> response = restClient.get()
                .uri(properties.vault().secretPrefix() + "/" + secretName)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.vault().token())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        Map<String, Object> data = (Map<String, Object>) response.get("data");
        Map<String, Object> secretData = data.containsKey("data") ? (Map<String, Object>) data.get("data") : data;
        Object value = secretData.get(key);
        if (value == null) {
            throw new IllegalStateException("Vault secret key not found: " + secretName + "/" + key);
        }
        return value.toString();
    }
}
