package com.autenticacion.jwt2.service;

import com.autenticacion.jwt2.configuracion.JwtU;
import com.autenticacion.jwt2.model.LoginReq;
import com.autenticacion.jwt2.model.RegisterReq;
import com.autenticacion.jwt2.model.ResetPaswordReq;
import com.autenticacion.jwt2.model.Usuario;
import com.autenticacion.jwt2.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UsuarioService {

    private final UsuarioRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtU jwtUtil;

    public UsuarioService(UsuarioRepository userRepository, PasswordEncoder passwordEncoder, JwtU jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public Mono<String> register(RegisterReq request) {
        return userRepository.findByName(request.username())
                .flatMap(existing -> Mono.<String>error(new RuntimeException("Username already exists")))
                .switchIfEmpty(userRepository.findByEmail(request.email())
                        .flatMap(existing -> Mono.<String>error(new RuntimeException("Email already exists")))
                        .switchIfEmpty(Mono.defer(() -> {
                            Usuario user = new Usuario(null, request.username(), passwordEncoder.encode(request.password()),
                                    request.email(), request.role(), null, null);
                            return userRepository.save(user)
                                    .map(saved -> jwtUtil.generateToken(saved.username(), saved.role()));
                        })));
    }

    public Mono<String> login(LoginReq request) {
        return userRepository.findByName(request.username())
                .filter(user -> passwordEncoder.matches(request.password(), user.password()))
                .switchIfEmpty(Mono.error(new RuntimeException("Invalid credentials")))
                .map(user -> jwtUtil.generateToken(user.username(), user.role()));
    }
    public Mono<String> requestPasswordReset(String email) {
        String token = UUID.randomUUID().toString();
        return userRepository.findByEmail(email)
                .switchIfEmpty(Mono.error(new RuntimeException("Email not found")))
                .flatMap(user -> userRepository.save(new Usuario(user.id(), user.username(), user.password(), user.email(),
                        user.role(), token, LocalDateTime.now().plusHours(1))))
                .map(user -> token);
    }

    public Mono<String> resetPassword(ResetPaswordReq request) {
        return userRepository.findByResetToken(request.token())
                .filter(user -> user.resetTokenExpiry() != null && user.resetTokenExpiry().isAfter(LocalDateTime.now()))
                .switchIfEmpty(Mono.error(new RuntimeException("Invalid or expired token")))
                .flatMap(user -> userRepository.save(new Usuario(user.id(), user.username(),
                        passwordEncoder.encode(request.newPasword()), user.email(), user.role(), null, null)))
                .map(user -> "Password reset successfully");
    }

}
