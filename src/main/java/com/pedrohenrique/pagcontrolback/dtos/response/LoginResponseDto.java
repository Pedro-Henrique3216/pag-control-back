package com.pedrohenrique.pagcontrolback.dtos.response;

public record LoginResponseDto(
        String token,
        String name
) {
}
