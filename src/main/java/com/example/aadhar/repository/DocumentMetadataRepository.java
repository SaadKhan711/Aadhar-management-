package com.example.aadhar.repository;

import com.example.aadhar.entity.DocumentMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DocumentMetadataRepository extends JpaRepository<DocumentMetadata, Long> {
    
    /**
     * Finds all document metadata for a given Aadhar number and a file type prefix.
     * This allows us to search for "image/" to get all JPEGs, PNGs, etc.
     * @param aadharNumber The Aadhar number of the person.
     * @param fileTypePrefix The prefix of the MIME type (e.g., "application/pdf", "image/").
     * @return A list of matching document metadata records.
     */
    List<DocumentMetadata> findByAadharDetailsAadharNumberAndFileTypeStartingWith(String aadharNumber, String fileTypePrefix);
}