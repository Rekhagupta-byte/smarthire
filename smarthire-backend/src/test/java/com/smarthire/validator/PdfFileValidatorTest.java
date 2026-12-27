package com.smarthire.validator;

import com.smarthire.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PdfFileValidatorTest {

    private final PdfFileValidator validator = new PdfFileValidator();

    @Test
    void shouldAcceptValidPdfFile() {
        byte[] content = "%PDF-1.4\nSample Resume Content".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.pdf", "application/pdf", content);

        assertDoesNotThrow(() -> validator.validate(file));
    }

    @Test
    void shouldRejectEmptyFile() {
        MockMultipartFile empty = new MockMultipartFile(
                "file", "resume.pdf", "application/pdf", new byte[0]);

        assertThrows(BadRequestException.class, () -> validator.validate(empty));
    }

    @Test
    void shouldRejectNonPdfExtension() {
        byte[] content = "%PDF-1.4".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.docx", "application/pdf", content);

        assertThrows(BadRequestException.class, () -> validator.validate(file));
    }

    @Test
    void shouldRejectFakePdfWithWrongMagicBytes() {
        byte[] fakeContent = "<html>not a pdf</html>".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile(
                "file", "fake.pdf", "application/pdf", fakeContent);

        assertThrows(BadRequestException.class, () -> validator.validate(file));
    }

    @Test
    void shouldRejectOversizedPdf() {
        byte[] oversized = new byte[(int) (PdfFileValidator.MAX_FILE_SIZE_BYTES + 1)];
        oversized[0] = '%';
        oversized[1] = 'P';
        oversized[2] = 'D';
        oversized[3] = 'F';
        MockMultipartFile file = new MockMultipartFile(
                "file", "large.pdf", "application/pdf", oversized);

        assertThrows(BadRequestException.class, () -> validator.validate(file));
    }
}
