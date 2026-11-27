package com.santiagosierra.auth_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TokenResponse {
    private String token;
    private String tokenType = "Bearer";

    public TokenResponse(String token) {
        this.token = token;
    }
}
