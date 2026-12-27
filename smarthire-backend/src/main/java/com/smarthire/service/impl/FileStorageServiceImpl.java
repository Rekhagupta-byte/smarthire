package com.smarthire.service.impl;

import com.smarthire.exception.BadRequestException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Local filesystem implementation for storing and retrieving PDF resumes securely.
 * Uses generated UUID filenames and path normalization to prevent path traversal attacks.
 */
@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final Path uploadRoot;

    public FileStorageServiceImpl(@Value("${app.file.upload-dir:./uploads/resumes}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadRoot);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not initialize resume upload directory", ex);
        }
    }

    @Override
    public String storeResume(MultipartFile file, Long candidateId) {
        String storedFileName = "c" + candidateId + "-" + UUID.randomUUID() + ".pdf";
        Path targetPath = resolveSafePath(storedFileName);

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            return storedFileName;
        } catch (IOException ex) {
            throw new BadRequestException("Failed to store resume file");
        }
    }

    @Override
    public Resource loadResumeAsResource(String storedFileName) {
        Path filePath = resolveSafePath(storedFileName);
        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Resume file not found on storage");
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("Resume file not found on storage");
        }
    }

    @Override
    public String resolveFilePath(String storedFileName) {
        return resolveSafePath(storedFileName).toString();
    }

    private Path resolveSafePath(String storedFileName) {
        Path resolved = this.uploadRoot.resolve(storedFileName).normalize();
        if (!resolved.startsWith(this.uploadRoot)) {
            throw new BadRequestException("Invalid file path");
        }
        return resolved;
    }
}
