package com.airline.service;

import com.airline.dto.request.*;
import com.airline.dto.response.UserProfileResponse;
import com.airline.entity.User;
import com.airline.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor @Transactional
public class UserService {
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long id) { return AuthService.mapProfile(findUser(id)); }

    public UserProfileResponse updateProfile(Long id, UpdateProfileRequest req) {
        User u = findUser(id);
        if (req.getFirstName() != null) u.setFirstName(req.getFirstName());
        if (req.getLastName() != null) u.setLastName(req.getLastName());
        if (req.getPhone() != null) u.setPhone(req.getPhone());
        if (req.getDateOfBirth() != null) u.setDateOfBirth(req.getDateOfBirth());
        if (req.getPassportNumber() != null) u.setPassportNumber(req.getPassportNumber());
        if (req.getNationality() != null) u.setNationality(req.getNationality());
        if (req.getGender() != null) u.setGender(req.getGender());
        return AuthService.mapProfile(userRepo.save(u));
    }

    public void changePassword(Long id, ChangePasswordRequest req) {
        User u = findUser(id);
        if (!encoder.matches(req.getCurrentPassword(), u.getPasswordHash()))
            throw new IllegalArgumentException("Current password is incorrect");
        u.setPasswordHash(encoder.encode(req.getNewPassword())); userRepo.save(u);
    }

    public void deactivateAccount(Long id) { findUser(id); userRepo.softDeleteUser(id); }

    @Transactional(readOnly = true)
    public Page<UserProfileResponse> searchUsers(String q, Pageable p) {
        return userRepo.searchUsers(q, p).map(AuthService::mapProfile);
    }

    private User findUser(Long id) {
        return userRepo.findById(id).orElseThrow(() -> new RuntimeException("User not found: " + id));
    }
}

