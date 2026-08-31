package com.securedocs.storage;

import com.securedocs.config.AppProperties;
import com.securedocs.secret.VaultSecretService;
import java.net.URI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
@Profile("!test")
public class S3Config {
    @Bean
    S3Client s3Client(AppProperties properties, VaultSecretService vaultSecretService) {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(
                vaultSecretService.get("storage", "access-key"),
                vaultSecretService.get("storage", "secret-key"));
        return S3Client.builder()
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .region(Region.of(properties.storage().region()))
                .endpointOverride(URI.create(properties.storage().endpoint()))
                .serviceConfiguration(config -> config.pathStyleAccessEnabled(properties.storage().pathStyleAccess()))
                .build();
    }
}
