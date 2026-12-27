package com.smarthire.validator;

import com.smarthire.exception.BadRequestException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

/**
 * Validates uploaded resume files to ensure they are genuine PDF documents
 * within the allowed 5MB limit.
 */
@Component
public class PdfFileValidator {

    public static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/x-pdf"
    );

    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Resume file is required");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("Resume file size must not exceed 5MB");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new BadRequestException("Only PDF files (.pdf) are allowed for resumes");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new BadRequestException("Invalid file content type. Expected application/pdf");
        }

        if (!hasPdfMagicHeader(file)) {
            throw new BadRequestException("Uploaded file is not a valid PDF document");
        }
    }

    private boolean hasPdfMagicHeader(MultipartFile file) {
        byte[] header = new byte[4];
        try (InputStream inputStream = file.getInputStream()) {
            int bytesRead = inputStream.read(header);
            if (bytesRead < 4) {
                return false;
            }
            return "%PDF".equals(new String(header, StandardCharsets.US_ASCII));
        } catch (IOException ex) {
            throw new BadRequestException("Unable to read uploaded file");
        }
    }
}
