package com.autenticacion.jwt2.controlador;

import com.autenticacion.jwt2.model.LoginReq;
import com.autenticacion.jwt2.model.RegisterReq;
import com.autenticacion.jwt2.model.ResetPaswordReq;
import com.autenticacion.jwt2.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
public class ControladorAut {
    private final UsuarioService userService;

    public ControladorAut(UsuarioService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<String> register(@Valid @RequestBody RegisterReq request) {
        return userService.register(request);
    }


    @PostMapping("/login")
    public Mono<String> login(@Valid @RequestBody LoginReq request) {
        return userService.login(request);
    }

    @PostMapping("/reset-password-request")
    public Mono<String> requestPasswordReset(@RequestParam String email) {
        return userService.requestPasswordReset(email);
    }

    @PostMapping("/reset-password")
    public Mono<String> resetPassword(@Valid @RequestBody ResetPaswordReq request) {
        return userService.resetPassword(request);
    }

    @GetMapping("/admin/test")
    public Mono<String> adminTest() {
        return Mono.just("Admin access granted");
    }
    @GetMapping("/user/test")
    public Mono<String> userTest() {
        return Mono.just("User or Client access granted");
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Mono<String> handleInvalidCredentials(RuntimeException ex) {
        return Mono.just("Credenciales inválidas");
    }

}
