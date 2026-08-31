package com.securedocs.storage;

public interface StorageService {
    StoredObject upload(String bucket, String objectKey, byte[] content, String contentType);
    byte[] download(String bucket, String objectKey);
    void delete(String bucket, String objectKey);
}
