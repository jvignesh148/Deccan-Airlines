package com.airline.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
@Data
@Builder
public class BookingResponse {
    private Long bookingId;
    private String pnr;
    private Long userId;
    private Long flightId;
    private String flightNumber;
    private String bookingType;
    private Integer totalPassengers;
    private BigDecimal totalFare;
    private String status;
    private String refundPolicy;
    private List<PassengerResponse> passengers;
    private LocalDateTime bookedAt;
}