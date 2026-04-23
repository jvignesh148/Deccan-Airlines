package com.airline.controller;

import com.airline.dto.response.*;
import com.airline.service.FlightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
@Tag(name = "Flights")
public class FlightController {

    private final FlightService flightService;

    @GetMapping("/search")
    @Operation(summary = "Search available flights")
    public ResponseEntity<List<FlightResponse>> search(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam LocalDate date,
            @RequestParam(defaultValue = "1") int passengers) {
        return ResponseEntity.ok(
                flightService.searchFlightsGet(
                        from, to, date, passengers));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get flight by ID")
    public ResponseEntity<FlightResponse> getById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                flightService.getFlightById(id));
    }

    @GetMapping("/tatkal")
    @Operation(summary = "Get Tatkal flights (departing within 24h)")
    public ResponseEntity<List<FlightResponse>> tatkalFlights() {
        return ResponseEntity.ok(
                flightService.getTatkalFlights());
    }

    @GetMapping("/{flightId}/seats")
    @Operation(summary = "Get seat map for a flight")
    public ResponseEntity<List<SeatResponse>> getSeats(
            @PathVariable Long flightId) {
        return ResponseEntity.ok(
                flightService.getAllSeats(flightId));
    }
}