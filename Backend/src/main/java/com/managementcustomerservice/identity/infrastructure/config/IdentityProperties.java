package com.managementcustomerservice.identity.infrastructure.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.net.URI;

@Validated
@ConfigurationProperties("app.identity")
public record IdentityProperties(@NotBlank String jwtKey, @NotNull URI publicUrl,
                                 @Email @NotBlank String mailSender,
                                 @Valid @NotNull Administrator administrator) {
    /**
     * The first account needs a stronger password than the public policy requires.
     */
    public record Administrator(
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z0-9]{8,20}$") @NotNull String username,
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).{12,30}$") @NotNull String password,
        @Email @NotBlank String email) {
        @Override
        public String toString() {
            return "Administrator[username=" + username + "]";
        }
    }

    @Override
    public String toString() {
        return "IdentityProperties[publicUrl=" + publicUrl + "]";
    }
}
