package com.securedocs;

import com.securedocs.storage.StorageService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class SecureDocsApplicationTests {
    @MockitoBean
    StorageService storageService;

    @Test
    void contextLoads() {}
}
