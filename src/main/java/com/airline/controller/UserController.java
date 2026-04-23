package com.airline.controller;

import com.airline.dto.request.*;
import com.airline.dto.response.*;
import com.airline.security.CustomUserDetailsService.CustomUserDetails;
import com.airline.service.SecurityQuestionService;
import com.airline.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management")
public class UserController {

    private final UserService userService;

    private final SecurityQuestionService sqService;

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    public ResponseEntity<UserProfileResponse> me(
            @AuthenticationPrincipal CustomUserDetails u) {
        return ResponseEntity.ok(
                userService.getProfile(u.getUserId()));
    }

    @PutMapping("/me")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    public ResponseEntity<UserProfileResponse> update(
            @AuthenticationPrincipal CustomUserDetails u,
            @Valid @RequestBody UpdateProfileRequest req) {
        return ResponseEntity.ok(
                userService.updateProfile(u.getUserId(), req));
    }

    @PutMapping("/me/password")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> changePass(
            @AuthenticationPrincipal CustomUserDetails u,
            @Valid @RequestBody ChangePasswordRequest req) {
        userService.changePassword(u.getUserId(), req);
        return ResponseEntity.ok(
                ApiResponse.ok("Password changed"));
    }

    @DeleteMapping("/me")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deactivate(
            @AuthenticationPrincipal CustomUserDetails u) {
        userService.deactivateAccount(u.getUserId());
        return ResponseEntity.ok(ApiResponse.ok("Deactivated"));
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserProfileResponse>> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(
                userService.searchUsers(query,
                        PageRequest.of(page, size)));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserProfileResponse> getById(
            @PathVariable Long userId) {
        return ResponseEntity.ok(
                userService.getProfile(userId));
    }

    @PostMapping("/security-question")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @Operation(summary = "Set security question and answer")
    public ResponseEntity<ApiResponse<Void>> setSecurityQuestion(
            @AuthenticationPrincipal CustomUserDetails u,
            @Valid @RequestBody SetSecurityQuestionRequest req) {
        sqService.setSecurityAnswer(u.getUserId(), req);
        return ResponseEntity.ok(ApiResponse.ok("Question set"));
    }

}