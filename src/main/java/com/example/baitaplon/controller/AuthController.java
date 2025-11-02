package com.example.baitaplon.controller;

import com.example.baitaplon.config.JwtTokenProvider;
import com.example.baitaplon.dto.AuthRequest;
import com.example.baitaplon.dto.AuthResponse;
import com.example.baitaplon.entity.User;
import com.example.baitaplon.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin("*")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // --- Register ---
    // AuthController.java
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (userService.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body("Tên đăng nhập đã tồn tại!");
        }
        user.setEnabled(true);
        userService.saveUser(user);
        return ResponseEntity.ok("Đăng ký thành công!");
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        try {
            System.out.println("Trying login: " + request.getUsername());

            UserDetails userDetailsFromDb = userService.loadUserByUsername(request.getUsername());
            System.out.println("UserDetails from DB: " + userDetailsFromDb);
            System.out.println("Password hash in DB: " + userDetailsFromDb.getPassword());
            System.out.println("Enabled: " + userDetailsFromDb.isEnabled());

            if (!userDetailsFromDb.isEnabled()) {
                return ResponseEntity.status(403).body("User is not enabled");
            }

            boolean passwordMatches = userService.checkPassword(request.getPassword(), userDetailsFromDb.getPassword());
            System.out.println("Password matches: " + passwordMatches);

            if (!passwordMatches) {
                return ResponseEntity.status(403).body("Bad credentials");
            }

            // ✅ Xác thực người dùng
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            // ✅ Chỉ tạo 1 token duy nhất
            String accessToken = jwtTokenProvider.generateToken(userDetails);

            // ✅ Trả về token (chỉ 1 token thôi)
            return ResponseEntity.ok(Map.of("token", accessToken));

        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
            return ResponseEntity.status(403).body("Login failed: " + e.getMessage());
        }
    }



    // --- Refresh token ---
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");

        String username = jwtTokenProvider.extractUsername(refreshToken);
        UserDetails userDetails = userService.loadUserByUsername(username);

        if (jwtTokenProvider.isTokenValid(refreshToken, userDetails)) {
            String newAccessToken = jwtTokenProvider.generateToken(userDetails);
            return ResponseEntity.ok(new AuthResponse(newAccessToken, refreshToken));
        }

        return ResponseEntity.badRequest().body("Refresh token không hợp lệ!");
    }

}
