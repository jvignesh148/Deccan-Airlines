package com.airline.controller;

import com.airline.dto.request.*;
import com.airline.dto.response.*;
import com.airline.security.CustomUserDetailsService.CustomUserDetails;
import com.airline.service.TatkalService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tatkal")
@RequiredArgsConstructor
@Tag(name = "Tatkal Booking")
public class TatkalController {

    private final TatkalService tatkalService;

    @PostMapping("/book")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    public ResponseEntity<BookingResponse> book(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody TatkalBookingRequest req) {
        req.setUserId(user.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tatkalService.createTatkalBooking(req));
    }

    @PostMapping("/confirm-payment")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    public ResponseEntity<BookingResponse> pay(
            @Valid @RequestBody PaymentRequest req) {
        return ResponseEntity.ok(
                tatkalService.confirmTatkalPayment(req));
    }
}