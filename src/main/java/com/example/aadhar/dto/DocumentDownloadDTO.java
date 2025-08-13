package com.example.aadhar.dto;


public record DocumentDownloadDTO(
    String fileName,
    String contentType,
    byte[] content
) {}
