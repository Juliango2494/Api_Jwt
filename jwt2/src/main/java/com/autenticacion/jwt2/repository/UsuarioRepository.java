package com.autenticacion.jwt2.repository;

import com.autenticacion.jwt2.model.Usuario;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

public interface UsuarioRepository extends R2dbcRepository<Usuario, Long> {
    Mono<Usuario> findByName(String username);
    Mono<Usuario> findByEmail(String email);
    Mono<Usuario> findByResetToken(String resetToken);
}
