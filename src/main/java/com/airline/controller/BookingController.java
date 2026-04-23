package com.airline.controller;

import com.airline.dto.request.*;
import com.airline.dto.response.*;
import com.airline.security.CustomUserDetailsService.CustomUserDetails;
import com.airline.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @Operation(summary = "Create a booking")
    public ResponseEntity<BookingResponse> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody CreateBookingRequest req) {
        req.setUserId(user.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.createBooking(req));
    }

    @PostMapping("/confirm-payment")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @Operation(summary = "Confirm payment")
    public ResponseEntity<BookingResponse> pay(
            @Valid @RequestBody PaymentRequest req) {
        return ResponseEntity.ok(
                bookingService.confirmPayment(req));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @Operation(summary = "List current user's bookings")
    public ResponseEntity<List<BookingResponse>> myBookings(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(
                bookingService.getUserBookings(
                        user.getUserId(),
                        PageRequest.of(page, size)).getContent());
    }

    @GetMapping("/{bookingId}")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @Operation(summary = "Get booking details by ID")
    public ResponseEntity<BookingResponse> getById(
            @PathVariable Long bookingId) {
        return ResponseEntity.ok(
                bookingService.getById(bookingId));
    }

    @GetMapping("/pnr/{pnr}")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @Operation(summary = "Get booking by PNR")
    public ResponseEntity<BookingResponse> byPnr(
            @PathVariable String pnr) {
        return ResponseEntity.ok(
                bookingService.getByPnr(pnr));
    }

    @PostMapping("/{bookingId}/cancel")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @Operation(summary = "Cancel booking")
    public ResponseEntity<Map<String, Object>> cancel(
            @PathVariable Long bookingId) {
        bookingService.cancelBookingById(bookingId);
        return ResponseEntity.ok(Map.of(
                "bookingId", bookingId,
                "status", "CANCELLED"
        ));
    }
}