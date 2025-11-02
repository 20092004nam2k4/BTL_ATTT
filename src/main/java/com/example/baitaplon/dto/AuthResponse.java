package com.example.baitaplon.dto;

import lombok.*;

@Data
@NoArgsConstructor
@Builder
@Getter
public class AuthResponse {
    private String accessToken;
    private String refreshToken;

    public AuthResponse(String accessToken, String refreshToken) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }

    // Getter / Setter
    public String getAccessToken() { return accessToken; }
    public String getRefreshToken() { return refreshToken; }
}