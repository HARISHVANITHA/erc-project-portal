package com.x10think.erc.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * Bound via @ModelAttribute from the multipart quotation form (spec section
 * 7) - a mutable class (not a record) because Spring's multipart form
 * binding requires a no-args constructor + setters.
 */
@Data
public class QuotationCreateRequestDTO {

    @NotBlank(message = "Client name is required")
    private String clientName;

    @NotBlank(message = "Client email is required")
    @Email(message = "Client email must be a valid email address")
    private String clientEmail;

    @NotBlank(message = "Location is required")
    private String clientLocation;

    @NotBlank(message = "Client contact number is required")
    @Pattern(regexp = "^[+]?[0-9 ()-]{7,20}$", message = "Client contact number is not a valid phone number")
    private String clientContact;

    @NotNull(message = "Job description is required")
    private Long jobDescriptionId;

    @NotNull(message = "Quotation PDF file is required")
    private MultipartFile file;
}
