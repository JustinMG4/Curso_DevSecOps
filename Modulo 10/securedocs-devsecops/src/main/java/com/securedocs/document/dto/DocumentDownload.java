package com.securedocs.document.dto;

public record DocumentDownload(String filename, String contentType, byte[] content) {}
