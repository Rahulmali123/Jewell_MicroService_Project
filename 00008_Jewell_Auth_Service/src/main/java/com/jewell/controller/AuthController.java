package com.jewell.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jewell.dto.AuthRequest;
import com.jewell.dto.AuthResponse;
import com.jewell.dto.RefreshRequest;
import com.jewell.repo.UserRepository;
import com.jewell.security.JwtUtil;
import com.jewell.security.TokenBlacklist;
import com.jewell.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService service;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private TokenBlacklist blacklist;

    // ✅ REGISTER
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest req) {
        return ResponseEntity.ok(service.register(req));
    }

    // ✅ LOGIN
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest req) {
        return ResponseEntity.ok(service.login(req));
    }

    // 🔄 REFRESH TOKEN
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshRequest req) {

        if (!jwtUtil.validate(req.getRefreshToken())) {
            throw new RuntimeException("Invalid refresh token ❌");
        }

        String email = jwtUtil.extractEmail(req.getRefreshToken());

        var user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        var roles = user.getRoles().stream()
                .map(r -> r.getName())
                .toList();

        String newAccessToken = jwtUtil.generateToken(email, roles);

        return ResponseEntity.ok(
                new AuthResponse(
                        newAccessToken,
                        req.getRefreshToken(),
                        user.getEmail(),
                        user.getName(),
                        roles
                )
        );
    }

    // 🚪 LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            blacklist.add(token);
        }

        return ResponseEntity.ok("Logged out successfully ✅");
    }
}