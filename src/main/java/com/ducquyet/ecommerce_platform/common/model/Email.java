package com.ducquyet.ecommerce_platform.common.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.validation.constraints.NotBlank;

import java.util.Locale;

public record Email(
        @NotBlank(message = "Email cannot be empty")
        @jakarta.validation.constraints.Email
        @JsonValue
        String value) {
    @JsonCreator
    public Email {
        if (value != null) {
            value = value.strip().toLowerCase(Locale.ROOT);
        }
    }
}
