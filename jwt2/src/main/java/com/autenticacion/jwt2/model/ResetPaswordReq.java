package com.autenticacion.jwt2.model;

import jakarta.validation.constraints.NotBlank;

public record ResetPaswordReq(
        @NotBlank String token,
        @NotBlank String newPasword
) {
}
