package com.airline.controller;

import com.airline.dto.request.*;
import com.airline.dto.response.*;
import com.airline.service.MealService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/meals")
@RequiredArgsConstructor
@Tag(name = "Meal Booking")
public class MealController {

    private final MealService mealService;

    @GetMapping("/menu")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    public ResponseEntity<List<MealItemResponse>> menu(
            @RequestParam(required = false) String mealType) {
        return ResponseEntity.ok(
                mealService.getMenu(mealType));
    }

    @PostMapping("/orders")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    public ResponseEntity<MealOrderResponse> order(
            @Valid @RequestBody CreateMealOrderRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mealService.createOrder(req));
    }

    @PutMapping("/orders/{id}")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    public ResponseEntity<MealOrderResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMealOrderRequest req) {
        return ResponseEntity.ok(
                mealService.updateOrder(id, req));
    }

    @DeleteMapping("/orders/{id}")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @PathVariable Long id) {
        mealService.cancelOrder(id);
        return ResponseEntity.ok(ApiResponse.ok("Cancelled"));
    }

    @GetMapping("/orders/booking/{bookingId}")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    public ResponseEntity<List<MealOrderResponse>> byBooking(
            @PathVariable Long bookingId) {
        return ResponseEntity.ok(
                mealService.getByBooking(bookingId));
    }

    @GetMapping("/orders/passenger/{passengerId}")
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    public ResponseEntity<List<MealOrderResponse>> byPassenger(
            @PathVariable Long passengerId) {
        return ResponseEntity.ok(
                mealService.getByPassenger(passengerId));
    }
}