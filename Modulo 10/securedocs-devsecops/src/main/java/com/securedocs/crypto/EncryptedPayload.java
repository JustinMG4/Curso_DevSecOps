package com.securedocs.crypto;

public record EncryptedPayload(byte[] bytes, String algorithm) {}
