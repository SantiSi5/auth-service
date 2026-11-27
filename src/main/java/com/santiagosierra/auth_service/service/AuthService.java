package com.santiagosierra.auth_service.service;

import com.santiagosierra.auth_service.dto.LoginRequest;
import com.santiagosierra.auth_service.entity.User;
import com.santiagosierra.auth_service.exception.InvalidCredentialsException;
import com.santiagosierra.auth_service.repository.UserRepository;
import com.santiagosierra.auth_service.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public String login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return jwtUtil.generateToken(user.getUsername());
    }
}
