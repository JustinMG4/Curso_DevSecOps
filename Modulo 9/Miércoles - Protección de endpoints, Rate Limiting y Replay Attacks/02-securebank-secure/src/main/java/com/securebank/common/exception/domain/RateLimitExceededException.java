package com.securebank.common.exception.domain;
public class RateLimitExceededException extends RuntimeException { public RateLimitExceededException(String message) { super(message); } }
