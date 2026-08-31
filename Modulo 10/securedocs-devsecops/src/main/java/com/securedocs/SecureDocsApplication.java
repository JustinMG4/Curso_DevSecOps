package com.securedocs;

import com.securedocs.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class SecureDocsApplication {
    public static void main(String[] args) {
        SpringApplication.run(SecureDocsApplication.class, args);
    }
}
