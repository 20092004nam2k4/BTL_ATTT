package com.example.baitaplon.service;

import com.example.baitaplon.config.JwtTokenProvider;
import com.example.baitaplon.dto.AuthRequest;
import com.example.baitaplon.dto.AuthResponse;
import com.example.baitaplon.entity.RefreshToken;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final com.example.baitaplon.service.UserService userService;
    private final RefreshTokenService refreshTokenService;
    private final JwtTokenProvider tokenProvider;
    private final AuditService auditService;

    public AuthService(com.example.baitaplon.service.UserService userService,
                       RefreshTokenService refreshTokenService,
                       JwtTokenProvider tokenProvider,
                       AuditService auditService) {
        this.userService = userService;
        this.refreshTokenService = refreshTokenService;
        this.tokenProvider = tokenProvider;
        this.auditService = auditService;
    }

    public AuthResponse login(AuthRequest request) {
        com.example.baitaplon.entity.User user = userService.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        if (!userService.checkPassword(request.getPassword(), user.getPassword())) {
            auditService.log("LOGIN_FAIL", user.getUsername(), "Invalid password");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        // Tạo access token và refresh token
        String accessToken = tokenProvider.generateToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        auditService.log("LOGIN_SUCCESS", user.getUsername(), "User logged in");

        // Trả về đối tượng phản hồi
        return new AuthResponse(accessToken, refreshToken.getToken());
    }

    public String generateAccessTokenForUser(User user) {
        return tokenProvider.generateToken((UserDetails) user);
    }
}
