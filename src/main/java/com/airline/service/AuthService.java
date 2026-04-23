package com.airline.service;

import com.airline.dto.request.*;
import com.airline.dto.response.*;
import com.airline.entity.*;
import com.airline.enums.Role;
import com.airline.repository.*;
import com.airline.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuthService {

    private final UserRepository userRepo;
    private final RefreshTokenRepository refreshRepo;
    private final PasswordEncoder encoder;
    private final JwtTokenProvider jwtProvider;
    private final AuthenticationManager authManager;

    @Value("${jwt.refresh-expiration-ms}")
    private Long refreshExpirationMs;

    public AuthResponse register(RegisterRequest req) {
        if (userRepo.existsByEmail(req.getEmail()))
            throw new RuntimeException("Email already registered: " + req.getEmail());
        User user = User.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .email(req.getEmail())
                .passwordHash(encoder.encode(req.getPassword()))
                .phone(req.getPhone())
                .dateOfBirth(req.getDateOfBirth())
                .nationality(req.getNationality())
                .gender(req.getGender())
                .role(Role.PASSENGER)
                .build();
        userRepo.save(user);
        return buildAuth(user);
    }

    public AuthResponse login(LoginRequest req) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        req.getEmail(), req.getPassword()));
        User user = userRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return buildAuth(user);
    }

    public AuthResponse refreshToken(String token) {
        RefreshToken rt = refreshRepo.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));
        if (rt.isExpired()) {
            refreshRepo.delete(rt);
            throw new RuntimeException("Refresh token expired");
        }
        User user = rt.getUser();
        refreshRepo.delete(rt);
        refreshRepo.flush();  // ensure delete completes before new insert
        return buildAuth(user);
    }

    public void logout(String token) {
        refreshRepo.deleteByToken(token);
    }

    private AuthResponse buildAuth(User user) {
        String access = jwtProvider.generateToken(user);

        // Delete existing refresh token and flush to DB
        refreshRepo.deleteByUser(user);
        refreshRepo.flush();  // ← THIS IS THE FIX

        // Now create new refresh token
        RefreshToken rt = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(refreshExpirationMs))
                .build();
        refreshRepo.save(rt);

        return AuthResponse.builder()
                .accessToken(access)
                .refreshToken(rt.getToken())
                .tokenType("Bearer")
                .expiresIn(jwtProvider.getExpirationMs())
                .user(mapProfile(user))
                .build();
    }

    public static UserProfileResponse mapProfile(User u) {
        return UserProfileResponse.builder()
                .userId(u.getUserId())
                .firstName(u.getFirstName())
                .lastName(u.getLastName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .dateOfBirth(u.getDateOfBirth())
                .passportNumber(u.getPassportNumber())
                .nationality(u.getNationality())
                .gender(u.getGender())
                .role(u.getRole())
                .createdAt(u.getCreatedAt())
                .build();
    }
}