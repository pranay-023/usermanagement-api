package com.example.usermanagement.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.example.usermanagement.dto.AuthResponse;
import com.example.usermanagement.dto.LoginRequest;
import com.example.usermanagement.dto.RegisterRequest;
import com.example.usermanagement.entity.RefreshToken;
import com.example.usermanagement.entity.Role;
import com.example.usermanagement.entity.User;
import com.example.usermanagement.repository.RefreshTokenRepository;
import com.example.usermanagement.repository.UserRepository;
import com.example.usermanagement.security.JwtUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    // ✅ Correct Logger
    private static final Logger logger =
            LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtUtil jwtUtil;

    // =========================
    // LOGIN
    // =========================
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {

        logger.info("Login attempt for username: {}", request.getUsername());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        User user = userRepository
                .findByUsername(request.getUsername())
                .orElseThrow(() -> {
                    logger.error("User not found during login: {}", request.getUsername());
                    return new RuntimeException("User not found");
                });

        String accessToken = jwtUtil.generateAccessToken(
                user.getUsername(),
                user.getRole().name()
        );

        String refreshToken = jwtUtil.generateRefreshToken(
                user.getUsername()
        );

        // One refresh token per user
        refreshTokenRepository.deleteByUserUsername(user.getUsername());
        logger.info("Old refresh tokens deleted for user: {}", user.getUsername());

        RefreshToken refreshTokenEntity = new RefreshToken();
        refreshTokenEntity.setToken(refreshToken);
        refreshTokenEntity.setUser(user);
        refreshTokenEntity.setExpiryDate(
                LocalDateTime.now().plusMinutes(jwtUtil.getRefreshExpiration())
        );

        refreshTokenRepository.save(refreshTokenEntity);

        logger.info("User logged in successfully: {}", user.getUsername());

        return ResponseEntity.ok(
                new AuthResponse(accessToken, refreshToken)
        );
    }

    // =========================
    // REGISTER
    // =========================
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid @RequestBody RegisterRequest request) {

        logger.info("Register attempt for username: {}", request.getUsername());

        if (userRepository.existsByUsername(request.getUsername())) {
            logger.warn("Registration failed - Username already exists: {}", request.getUsername());
            return ResponseEntity.badRequest().body("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            logger.warn("Registration failed - Email already exists: {}", request.getEmail());
            return ResponseEntity.badRequest().body("Email already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setRole(Role.ROLE_USER);
        user.setEnabled(true);

        userRepository.save(user);

        logger.info("User registered successfully: {}", request.getUsername());

        return ResponseEntity.ok("User registered successfully");
    }

    // =========================
    // REFRESH TOKEN
    // =========================
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(
            @RequestBody Map<String, String> request) {

        logger.info("Refresh token request received");

        String refreshToken = request.get("refreshToken");

        if (refreshToken == null || refreshToken.isBlank()) {
            logger.error("Refresh token missing in request");
            throw new RuntimeException("Refresh token is missing");
        }

        RefreshToken storedToken = refreshTokenRepository
                .findByToken(refreshToken)
                .orElseThrow(() -> {
                    logger.error("Refresh token not found in database");
                    return new RuntimeException("Refresh token not found");
                });

        if (storedToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            logger.warn("Refresh token expired for user: {}",
                    storedToken.getUser().getUsername());
            throw new RuntimeException("Refresh token is expired");
        }

        if (!jwtUtil.validateToken(refreshToken)
                || !jwtUtil.isRefreshToken(refreshToken)) {
            logger.error("Invalid refresh token provided");
            throw new RuntimeException("Invalid refresh token");
        }

        String username = jwtUtil.extractUsername(refreshToken);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    logger.error("User not found during refresh: {}", username);
                    return new RuntimeException("User not found");
                });

        String newAccessToken =
                jwtUtil.generateAccessToken(username, user.getRole().name());

        logger.info("New access token generated for user: {}", username);

        return ResponseEntity.ok(
                new AuthResponse(newAccessToken, refreshToken)
        );
    }

    // =========================
    // LOGOUT
    // =========================
    @Transactional
    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @RequestBody Map<String, String> request) {

        logger.info("Logout request received");

        String refreshToken = request.get("refreshToken");

        if (refreshToken == null || refreshToken.isBlank()) {
            logger.error("Logout failed - Refresh token missing");
            throw new RuntimeException("Refresh token is missing");
        }

        refreshTokenRepository.deleteBytoken(refreshToken);

        logger.info("User logged out successfully");

        return ResponseEntity.ok("Logged out successfully");
    }
}