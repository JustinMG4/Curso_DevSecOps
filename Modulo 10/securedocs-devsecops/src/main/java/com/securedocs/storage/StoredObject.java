package com.securedocs.storage;

public record StoredObject(String bucket, String objectKey, long sizeBytes) {}
