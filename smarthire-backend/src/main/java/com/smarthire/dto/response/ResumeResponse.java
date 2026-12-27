package com.smarthire.dto.response;

import java.time.Instant;

/**
 * Response DTO representing uploaded PDF resume metadata.
 */
public class ResumeResponse {

    private Long id;
    private String originalFileName;
    private String contentType;
    private long fileSizeBytes;
    private boolean active;
    private Instant uploadedAt;

    public ResumeResponse() {
    }

    public ResumeResponse(
            Long id,
            String originalFileName,
            String contentType,
            long fileSizeBytes,
            boolean active,
            Instant uploadedAt) {
        this.id = id;
        this.originalFileName = originalFileName;
        this.contentType = contentType;
        this.fileSizeBytes = fileSizeBytes;
        this.active = active;
        this.uploadedAt = uploadedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public void setFileSizeBytes(long fileSizeBytes) {
        this.fileSizeBytes = fileSizeBytes;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(Instant uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}
