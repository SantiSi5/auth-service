package com.santiagosierra.auth_service.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class SampleProtectedController {

    @GetMapping("/profile")
    public Map<String, Object> profile(Authentication auth) {
        return Map.of("username", auth.getName(), "authorities", auth.getAuthorities().toString());
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> admin() {
        return Map.of("message", "Solo para ADMIN");
    }
}