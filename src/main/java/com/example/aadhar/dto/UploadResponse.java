package com.example.aadhar.dto;


public record UploadResponse(
    Long certificateId,
    String fileName,
    long fileSize,
    String message
) {}
