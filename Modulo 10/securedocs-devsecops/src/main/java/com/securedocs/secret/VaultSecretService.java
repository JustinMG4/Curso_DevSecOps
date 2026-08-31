package com.securedocs.secret;

import com.securedocs.config.AppProperties;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class VaultSecretService {

    private static final String VAULT_TOKEN_HEADER = "X-Vault-Token";

    private final AppProperties properties;
    private final RestClient restClient;
    private final Map<String, String> cache = new ConcurrentHashMap<>();

    private volatile String clientToken;

    public VaultSecretService(
            AppProperties properties,
            RestClient.Builder builder
    ) {
        this.properties = properties;
        this.restClient = builder
                .baseUrl(properties.vault().uri())
                .build();
    }

    public String get(String secretName, String key) {
        return cache.computeIfAbsent(
                secretName + ":" + key,
                ignored -> fetch(secretName, key)
        );
    }

    @SuppressWarnings("unchecked")
    private String fetch(String secretName, String key) {

        Map<String, Object> response = restClient.get()
                .uri(properties.vault().secretPrefix() + "/" + secretName)
                .header(VAULT_TOKEN_HEADER, getClientToken())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (response == null) {
            throw new IllegalStateException("Empty response from Vault");
        }

        Map<String, Object> data =
                (Map<String, Object>) response.get("data");

        Map<String, Object> secretData =
                (Map<String, Object>) data.get("data");

        Object value = secretData.get(key);

        if (value == null) {
            throw new IllegalStateException(
                    "Vault secret key not found: "
                            + secretName + "/" + key
            );
        }

        return value.toString();
    }

    private String getClientToken() {
        if (clientToken == null) {
            synchronized (this) {
                if (clientToken == null) {
                    clientToken = authenticate();
                }
            }
        }

        return clientToken;
    }

    @SuppressWarnings("unchecked")
    private String authenticate() {

        String roleId = readSecretFile(
                properties.vault().roleIdFile()
        );

        String secretId = readSecretFile(
                properties.vault().secretIdFile()
        );

        Map<String, Object> response = restClient.post()
                .uri("/v1/auth/approle/login")
                .body(Map.of(
                        "role_id", roleId,
                        "secret_id", secretId
                ))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (response == null) {
            throw new IllegalStateException(
                    "Empty authentication response from Vault"
            );
        }

        Map<String, Object> auth =
                (Map<String, Object>) response.get("auth");

        if (auth == null || auth.get("client_token") == null) {
            throw new IllegalStateException(
                    "Vault AppRole authentication failed"
            );
        }

        return auth.get("client_token").toString();
    }

    private String readSecretFile(String file) {
        try {
            return Files.readString(Path.of(file)).trim();
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Unable to read Vault credential file",
                    ex
            );
        }
    }
}
