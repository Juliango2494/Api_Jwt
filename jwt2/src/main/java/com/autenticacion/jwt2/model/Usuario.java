package com.autenticacion.jwt2.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("usuarios")

public record Usuario(
        @Id Long id,
        String username,
        String password,
        String email,
        String role,
        String resetToken,
        java.time.LocalDateTime resetTokenExpiry
) {
}
