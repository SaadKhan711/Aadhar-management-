package com.example.aadhar.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "document_content")
public class DocumentContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // We remove @Lob to let Hibernate default to 'bytea'
    @Column(name = "content_byte", nullable = false)
    private byte[] content;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public byte[] getContent() { return content; }
    public void setContent(byte[] content) { this.content = content; }
}
