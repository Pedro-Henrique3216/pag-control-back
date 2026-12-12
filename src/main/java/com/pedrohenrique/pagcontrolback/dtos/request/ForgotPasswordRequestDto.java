package com.pedrohenrique.pagcontrolback.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequestDto(
        @NotBlank
        @Email(message = "Email not valid")
        String email
) {
}
