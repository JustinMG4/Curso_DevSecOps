package com.securedocs.crypto;

import com.securedocs.secret.VaultSecretService;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

@Service
public class CryptoService {
    private static final byte VERSION = 1;
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final String ALGORITHM = "AES-256-GCM";

    private final VaultSecretService vaultSecretService;
    private final SecureRandom secureRandom = new SecureRandom();

    public CryptoService(VaultSecretService vaultSecretService) {
        this.vaultSecretService = vaultSecretService;
    }

    public EncryptedPayload encrypt(byte[] plaintext) {
        try {
            byte[] iv = new byte[IV_BYTES];
            secureRandom.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, encryptionKey(), new GCMParameterSpec(TAG_BITS, iv));
            byte[] ciphertext = cipher.doFinal(plaintext);
            ByteBuffer payload = ByteBuffer.allocate(1 + IV_BYTES + ciphertext.length);
            payload.put(VERSION).put(iv).put(ciphertext);
            return new EncryptedPayload(payload.array(), ALGORITHM);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Document encryption failed", ex);
        }
    }

    public byte[] decrypt(byte[] payload) {
        try {
            ByteBuffer buffer = ByteBuffer.wrap(payload);
            byte version = buffer.get();
            if (version != VERSION) {
                throw new IllegalArgumentException("Unsupported encrypted payload version");
            }
            byte[] iv = new byte[IV_BYTES];
            buffer.get(iv);
            byte[] ciphertext = new byte[buffer.remaining()];
            buffer.get(ciphertext);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, encryptionKey(), new GCMParameterSpec(TAG_BITS, iv));
            return cipher.doFinal(ciphertext);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Document decryption failed", ex);
        }
    }

    public String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("SHA-256 calculation failed", ex);
        }
    }

    private SecretKeySpec encryptionKey() {
        byte[] key = Base64.getDecoder().decode(vaultSecretService.get("crypto", "encryption-key"));
        if (key.length != 32) {
            throw new IllegalStateException("AES-256 key must be exactly 32 bytes");
        }
        return new SecretKeySpec(key, "AES");
    }
}
