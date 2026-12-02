package com.pedrohenrique.pagcontrolback.dtos.command;

public record UpdateUserCommand(
        String name,
        String fantasyName,
        String email,
        String phone
) {
}
