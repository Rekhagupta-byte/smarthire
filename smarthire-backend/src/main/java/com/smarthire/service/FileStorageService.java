package com.smarthire.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * Abstraction for storing and loading uploaded PDF resume files safely on disk.
 */
public interface FileStorageService {

    /**
     * Stores a validated MultipartFile using a generated unique filename
     * and returns the stored filename.
     */
    String storeResume(MultipartFile file, Long candidateId);

    /**
     * Loads a stored resume file as a Spring Resource for streaming download.
     */
    Resource loadResumeAsResource(String storedFileName);

    /**
     * Returns the absolute normalized file path string for a stored resume filename.
     */
    String resolveFilePath(String storedFileName);
}
