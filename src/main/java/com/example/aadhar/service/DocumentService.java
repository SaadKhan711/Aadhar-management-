package com.example.aadhar.service;

import com.example.aadhar.dto.DocumentDownloadDTO;
import com.example.aadhar.entity.AadharDetails;
import com.example.aadhar.entity.DocumentContent;
import com.example.aadhar.entity.DocumentMetadata;
import com.example.aadhar.repository.AadharDetailsRepository;
import com.example.aadhar.repository.DocumentContentRepository;
import com.example.aadhar.repository.DocumentMetadataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    @Autowired
    private DocumentMetadataRepository metadataRepository;
    @Autowired
    private DocumentContentRepository contentRepository;
    @Autowired
    private AadharDetailsRepository aadharDetailsRepository;

    @Transactional
    public DocumentMetadata uploadDocument(MultipartFile file, String aadharNumber, String documentType) throws IOException {
        AadharDetails aadharDetails = aadharDetailsRepository.findByAadharNumber(aadharNumber)
                .orElseThrow(() -> new RuntimeException("Aadhar record not found for number: " + aadharNumber));

        DocumentContent content = new DocumentContent();
        content.setContent(file.getBytes());
        DocumentContent savedContent = contentRepository.save(content);

        DocumentMetadata metadata = new DocumentMetadata();
        metadata.setFileName(file.getOriginalFilename());
        metadata.setFileType(file.getContentType());
        metadata.setFileSize(file.getSize());
        metadata.setUploadTimestamp(LocalDateTime.now());
        metadata.setDocumentType(documentType);
        metadata.setAadharDetails(aadharDetails);
        metadata.setContentId(savedContent.getId());

        return metadataRepository.save(metadata);
    }

    @Transactional(readOnly = true)
    public Optional<DocumentDownloadDTO> getDocumentForDownload(Long documentId) {
        return metadataRepository.findById(documentId)
            .flatMap(metadata -> contentRepository.findById(metadata.getContentId())
                    .map(content -> new DocumentDownloadDTO(metadata.getFileName(), metadata.getFileType(), content.getContent()))
            );
    }

    @Transactional(readOnly = true)
    public List<DocumentDownloadDTO> getDocumentsForArchiving(String aadharNumber, String fileTypePrefix) {
        // 1. Find all metadata records matching the criteria in one query.
        List<DocumentMetadata> metadataList = metadataRepository.findByAadharDetailsAadharNumberAndFileTypeStartingWith(aadharNumber, fileTypePrefix);

        if (metadataList.isEmpty()) {
            return List.of(); // Return an empty list if no metadata is found.
        }

        // 2. Collect all the content IDs from the metadata.
        List<Long> contentIds = metadataList.stream()
                .map(DocumentMetadata::getContentId)
                .collect(Collectors.toList());

        // 3. Fetch all the corresponding content in a single database query.
        Map<Long, DocumentContent> contentMap = contentRepository.findAllById(contentIds).stream()
                .collect(Collectors.toMap(DocumentContent::getId, content -> content));

        // 4. Combine the metadata and content into DTOs.
        return metadataList.stream()
                .map(metadata -> {
                    DocumentContent content = contentMap.get(metadata.getContentId());
                    if (content != null) {
                        return new DocumentDownloadDTO(metadata.getFileName(), metadata.getFileType(), content.getContent());
                    }
                    return null;
                })
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
    }
}