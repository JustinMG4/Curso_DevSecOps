package com.example.secureorders.exception;

public record ApiErrorResponse(int status, String error, String message) { }
