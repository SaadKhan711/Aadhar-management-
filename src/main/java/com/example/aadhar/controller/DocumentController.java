package com.example.aadhar.controller;

import com.example.aadhar.dto.DocumentDownloadDTO;
import com.example.aadhar.dto.UploadResponse;
import com.example.aadhar.entity.DocumentMetadata;
import com.example.aadhar.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RestController
@RequestMapping("/api/documents")
@Tag(name = "Document Management API", description = "APIs for uploading and managing documents")
@CrossOrigin(origins = "*")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    // --- Upload Endpoints ---
    @PostMapping(value = "/{aadharNumber}/birth-certificate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a Birth Certificate")
    public ResponseEntity<?> uploadBirthCertificate(@PathVariable String aadharNumber, @RequestParam("file") MultipartFile file) {
        return uploadFile(aadharNumber, file, "BIRTH_CERTIFICATE");
    }

    @PostMapping(value = "/{aadharNumber}/address-proof", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload an Address Proof")
    public ResponseEntity<?> uploadAddressProof(@PathVariable String aadharNumber, @RequestParam("file") MultipartFile file) {
        return uploadFile(aadharNumber, file, "ADDRESS_PROOF");
    }

    @PostMapping(value = "/{aadharNumber}/profile-photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a Profile Photo")
    public ResponseEntity<?> uploadProfilePhoto(@PathVariable String aadharNumber, @RequestParam("file") MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid file type. Please upload an image.");
        }
        return uploadFile(aadharNumber, file, "PROFILE_PHOTO");
    }

    private ResponseEntity<?> uploadFile(String aadharNumber, MultipartFile file, String docType) {
        try {
            DocumentMetadata metadata = documentService.uploadDocument(file, aadharNumber, docType);
            var response = new UploadResponse(metadata.getId(), metadata.getFileName(), metadata.getFileSize(), docType + " uploaded successfully.");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Could not upload file: " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // --- Download Endpoints ---
    @GetMapping("/{aadharNumber}/archive")
    @Operation(summary = "Download multiple documents as a ZIP archive",
               description = "Downloads all documents of a specific type (e.g., 'pdf' or 'image') for a person.")
    public ResponseEntity<byte[]> downloadDocumentsAsZip(
            @PathVariable String aadharNumber,
            @RequestParam("type") String type) {

        String mimeTypePrefix = switch (type.toLowerCase()) {
            case "pdf" -> "application/pdf";
            case "image" -> "image/";
            case "text" -> "text/plain";
            default -> type.toLowerCase();
        };

        List<DocumentDownloadDTO> documents = documentService.getDocumentsForArchiving(aadharNumber, mimeTypePrefix);

        if (documents.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ZipOutputStream zos = new ZipOutputStream(baos);

            for (DocumentDownloadDTO doc : documents) {
                ZipEntry entry = new ZipEntry(doc.fileName());
                zos.putNextEntry(entry);
                zos.write(doc.content());
                zos.closeEntry();
            }
            zos.close();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            String zipFileName = aadharNumber + "_" + type + "_documents.zip";
            headers.setContentDispositionFormData("attachment", zipFileName);

            return new ResponseEntity<>(baos.toByteArray(), headers, HttpStatus.OK);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/preview/{documentId}")
    @Operation(summary = "Preview a document by its metadata ID", description = "Retrieves a document's binary content for inline browser viewing.")
    public ResponseEntity<byte[]> previewDocument(@PathVariable Long documentId) {
        Optional<DocumentDownloadDTO> documentDtoOptional = documentService.getDocumentForDownload(documentId);

        if (documentDtoOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        DocumentDownloadDTO document = documentDtoOptional.get();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(document.contentType()));
        headers.setContentDispositionFormData("inline", document.fileName());

        CacheControl cacheControl = CacheControl.noCache().mustRevalidate();
        
        return ResponseEntity.ok()
                .cacheControl(cacheControl)
                .headers(headers)
                .body(document.content());
    }
}