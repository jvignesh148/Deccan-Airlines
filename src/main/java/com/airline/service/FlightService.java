package com.airline.service;

import com.airline.dto.response.*;
import com.airline.entity.Flight;
import com.airline.entity.Seat;
import com.airline.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FlightService {

    private final FlightRepository flightRepo;
    private final SeatRepository seatRepo;

    // GET with query params (matches contract)
    public List<FlightResponse> searchFlightsGet(
            String from, String to,
            LocalDate date, int passengers) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);
        return flightRepo.searchFlights(
                        from.toUpperCase(), to.toUpperCase(),
                        start, end, passengers)
                .stream()
                .map(this::mapFlight)
                .collect(Collectors.toList());
    }

    public FlightResponse getFlightById(Long id) {
        Flight f = flightRepo.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Flight not found: " + id));
        return mapFlight(f);
    }

    public List<FlightResponse> getTatkalFlights() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoff = now.plusHours(24);
        return flightRepo.findAll().stream()
                .filter(f -> "SCHEDULED".equals(f.getStatus()))
                .filter(f -> f.getDepartureTime().isAfter(now)
                        && f.getDepartureTime().isBefore(cutoff))
                .filter(f -> f.getAvailableTatkalSeats() > 0)
                .map(this::mapFlight)
                .collect(Collectors.toList());
    }

    // Returns ALL seats (available + booked) to show full seat map
    public List<SeatResponse> getAllSeats(Long flightId) {
        return seatRepo.findAll().stream()
                .filter(s -> s.getFlightId().equals(flightId))
                .map(this::mapSeat)
                .collect(Collectors.toList());
    }

    // Keep these for internal use by BookingService/TatkalService
    public List<SeatResponse> getRegularSeats(Long flightId) {
        return seatRepo
                .findByFlightIdAndIsAvailableTrueAndIsTatkalFalse(flightId)
                .stream().map(this::mapSeat)
                .collect(Collectors.toList());
    }

    public List<SeatResponse> getTatkalSeats(Long flightId) {
        return seatRepo
                .findByFlightIdAndIsAvailableTrueAndIsTatkalTrue(flightId)
                .stream().map(this::mapSeat)
                .collect(Collectors.toList());
    }

    private FlightResponse mapFlight(Flight f) {
        return FlightResponse.builder()
                .flightId(f.getFlightId())
                .flightNumber(f.getFlightNumber())
                .airlineName(f.getAirlineName())
                .originCode(f.getOriginCode())
                .destCode(f.getDestCode())
                .departureTime(f.getDepartureTime())
                .arrivalTime(f.getArrivalTime())
                .availableSeats(f.getAvailableSeats())
                .availableTatkalSeats(f.getAvailableTatkalSeats())
                .baseFare(f.getBaseFare())
                .status(f.getStatus())
                .build();
    }

    private SeatResponse mapSeat(Seat s) {
        return SeatResponse.builder()
                .seatId(s.getSeatId())
                .seatNumber(s.getSeatNumber())
                .cabinClass(s.getCabinClass().name())
                .seatType(s.getSeatType().name())
                .isAvailable(s.getIsAvailable())
                .isTatkal(s.getIsTatkal())
                .priceModifier(s.getPriceModifier())
                .build();
    }
}