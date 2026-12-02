package com.pedrohenrique.pagcontrolback.dtos.request;

import com.pedrohenrique.pagcontrolback.model.PersonType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UserUpdateDto(
        @NotBlank
        String name,
        String fantasyName,
        @NotBlank
        @Email(message = "Email not valid")
        String email,
        @NotBlank
        @Pattern(
                regexp = "^\\(?\\d{2}\\)?\\s?9?\\d{4}-?\\d{4}$",
                message = "Phone not valid"
        )
        String phone
) {
}
