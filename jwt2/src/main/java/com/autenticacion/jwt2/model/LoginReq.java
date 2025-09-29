package com.autenticacion.jwt2.model;

import jakarta.validation.constraints.NotBlank;

public record LoginReq(
        @NotBlank String username,
        @NotBlank String password
) {
}
