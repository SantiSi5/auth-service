package com.santiagosierra.auth_service.controller;

import com.santiagosierra.auth_service.dto.LoginRequest;
import com.santiagosierra.auth_service.dto.TokenResponse;
import com.santiagosierra.auth_service.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request);
        return new TokenResponse(token);
    }
}
