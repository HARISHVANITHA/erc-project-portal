package com.x10think.erc.validation;

import com.x10think.erc.exception.InvalidFileException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure unit test, no Spring context - fast feedback on the one rule the
 * spec is most explicit about: PDF-only uploads (spec section 7/27/38).
 */
class PdfFileValidatorTest {

    private static final long MAX_SIZE = 10 * 1024 * 1024;
    private static final byte[] REAL_PDF_BYTES = "%PDF-1.4\n...".getBytes();

    @Test
    void acceptsAGenuinePdf() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "quotation.pdf", "application/pdf", REAL_PDF_BYTES);

        assertDoesNotThrow(() -> PdfFileValidator.validate(file, MAX_SIZE));
    }

    @Test
    void rejectsAnEmptyFile() {
        MockMultipartFile file = new MockMultipartFile("file", "quotation.pdf", "application/pdf", new byte[0]);

        assertThrows(InvalidFileException.class, () -> PdfFileValidator.validate(file, MAX_SIZE));
    }

    @Test
    void rejectsAFileOverTheSizeLimit() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "quotation.pdf", "application/pdf", REAL_PDF_BYTES);

        assertThrows(InvalidFileException.class, () -> PdfFileValidator.validate(file, 1)); // 1-byte limit
    }

    @Test
    void rejectsAWrongExtensionEvenWithPdfContentType() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "quotation.docx", "application/pdf", REAL_PDF_BYTES);

        assertThrows(InvalidFileException.class, () -> PdfFileValidator.validate(file, MAX_SIZE));
    }

    @Test
    void rejectsAWrongDeclaredContentType() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "quotation.pdf", "application/msword", REAL_PDF_BYTES);

        assertThrows(InvalidFileException.class, () -> PdfFileValidator.validate(file, MAX_SIZE));
    }

    /**
     * The important one: an executable renamed to "quotation.pdf" with a
     * spoofed "application/pdf" content-type header must still be rejected,
     * because only the byte-level magic-number check can catch this - the
     * extension and declared content-type are both attacker-controlled.
     */
    @Test
    void rejectsAnExecutableDisguisedAsAPdf() {
        byte[] fakeExeBytes = "MZ\u0090\u0000...this is actually an executable".getBytes();
        MockMultipartFile file = new MockMultipartFile(
                "file", "quotation.pdf", "application/pdf", fakeExeBytes);

        InvalidFileException ex = assertThrows(InvalidFileException.class,
                () -> PdfFileValidator.validate(file, MAX_SIZE));
        assertTrue(ex.getMessage().toLowerCase().contains("not a valid pdf"));
    }
}
