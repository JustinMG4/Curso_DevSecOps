package com.securedocs.crypto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.securedocs.secret.VaultSecretService;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CryptoServiceTest {
    @Mock
    VaultSecretService vaultSecretService;

    @InjectMocks
    CryptoService cryptoService;

    @Test
    void encryptsAndDecryptsWithAesGcm() {
        when(vaultSecretService.get("crypto", "encryption-key"))
                .thenReturn("U2VjdXJlRG9jc0xhYkFlczI1NktleS0zMkJ5dGVzISE=");

        byte[] plaintext = "secure document".getBytes(StandardCharsets.UTF_8);
        EncryptedPayload encrypted = cryptoService.encrypt(plaintext);

        assertThat(encrypted.algorithm()).isEqualTo("AES-256-GCM");
        assertThat(encrypted.bytes()).isNotEqualTo(plaintext);
        assertThat(cryptoService.decrypt(encrypted.bytes())).isEqualTo(plaintext);
    }
}
