package com.airline.controller;

import com.airline.dto.request.*;
import com.airline.dto.response.*;
import com.airline.security.CustomUserDetailsService.CustomUserDetails;
import com.airline.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;
    private final SecurityQuestionService sqService;

    @PostMapping("/register")
    @Operation(summary = "Register new user")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.register(req));
    }

    @PostMapping("/login")
    @Operation(summary = "Login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh token")
    public ResponseEntity<AuthResponse> refresh(
            @RequestParam String refreshToken) {
        return ResponseEntity.ok(
                authService.refreshToken(refreshToken));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestParam String refreshToken) {
        authService.logout(refreshToken);
        return ResponseEntity.ok(ApiResponse.ok("Logged out"));
    }

    @GetMapping("/security-questions")
    @Operation(summary = "Get all security questions")
    public ResponseEntity<List<SecurityQuestionResponse>> getQuestions() {
        return ResponseEntity.ok(sqService.getAllQuestions());
    }

    @PostMapping("/security-question")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Set security Q&A (auth required)")
    public ResponseEntity<ApiResponse<Void>> setQuestion(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody SetSecurityQuestionRequest req) {
        sqService.setSecurityAnswer(user.getUserId(), req);
        return ResponseEntity.ok(ApiResponse.ok("Question set"));
    }

    @GetMapping("/forgot-password")
    @Operation(summary = "Get user's security question")
    public ResponseEntity<SecurityQuestionResponse> forgotPassword(
            @RequestParam @Email String email) {
        return ResponseEntity.ok(
                sqService.getUserQuestion(email));
    }

    @PostMapping("/verify-security-answer")
    @Operation(summary = "Verify answer")
    public ResponseEntity<ApiResponse<Void>> verifyAnswer(
            @Valid @RequestBody VerifySecurityAnswerRequest req) {
        sqService.verifyAnswer(req);
        return ResponseEntity.ok(ApiResponse.ok("Answer verified"));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password with answer")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordWithAnswerRequest req) {
        sqService.resetPassword(req);
        return ResponseEntity.ok(
                ApiResponse.ok("Password reset successful"));
    }
}