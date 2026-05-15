package com.fuchsitsolutions.taskmanager.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Registrierungs-Payload. Passwort-Policy: min. 12 Zeichen, mind. 1 Großbuchstabe,
 * 1 Kleinbuchstabe, 1 Ziffer, 1 Sonderzeichen — entspricht BSI-Empfehlung.
 * ISO 27001 A.5.17, NIS2 Art. 21(2)(i).
 */
public record RegisterRequest(
        @NotBlank
        @Size(min = 3, max = 50)
        @Pattern(regexp = "^[A-Za-z0-9_.-]+$", message = "username allows letters, digits, _ . -")
        String username,

        @NotBlank @Email @Size(max = 254)
        String email,

        @NotBlank
        @Size(min = 12, max = 128, message = "password must be 12-128 characters")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).+$",
                message = "password must contain uppercase, lowercase, digit and special character"
        )
        String password
) {
}
