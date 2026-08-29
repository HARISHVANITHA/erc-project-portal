package com.x10think.erc.validation;

import com.x10think.erc.exception.InvalidFileException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;

/**
 * PDF upload validation (spec section 27/38): extension, declared content
 * type, AND the actual file bytes (magic number) must all agree - an
 * executable renamed to "quotation.pdf" with a spoofed content-type header
 * is still rejected, because only the byte check can't be spoofed client-side.
 */
public final class PdfFileValidator {

    private static final byte[] PDF_MAGIC = "%PDF".getBytes();

    private PdfFileValidator() {
    }

    public static void validate(MultipartFile file, long maxSizeBytes) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("A quotation PDF file is required");
        }
        if (file.getSize() > maxSizeBytes) {
            throw new InvalidFileException(
                    "File exceeds the maximum allowed size of " + (maxSizeBytes / (1024 * 1024)) + "MB");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new InvalidFileException("Only PDF files are accepted");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.equalsIgnoreCase("application/pdf")) {
            throw new InvalidFileException("Only PDF files are accepted");
        }

        try {
            byte[] header = file.getInputStream().readNBytes(PDF_MAGIC.length);
            if (!Arrays.equals(header, PDF_MAGIC)) {
                throw new InvalidFileException("The uploaded file is not a valid PDF");
            }
        } catch (IOException e) {
            throw new InvalidFileException("Could not read the uploaded file");
        }
    }
}
