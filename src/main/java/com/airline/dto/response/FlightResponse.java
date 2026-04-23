package com.airline.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
@Builder
public class FlightResponse {
    private Long flightId;
    private String flightNumber;
    private String airlineName;
    private String originCode;
    private String destCode;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private Integer availableSeats;
    private Integer availableTatkalSeats;
    private BigDecimal baseFare;
    private String status;
}
