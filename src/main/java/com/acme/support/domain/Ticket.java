package com.acme.support.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record Ticket (
        @NotBlank String id,
        @NotBlank String subject,
        @NotBlank String body,
        @NotBlank String language,
        @NotBlank String customerTier,
        @NotNull Integer slaHoursRemaining,
        @NotNull List<String> tags){
}
