package com.airline.dto.response;

import lombok.*;
import java.math.BigDecimal;
@Data
@Builder
public class SeatResponse {
    private Long seatId;
    private String seatNumber;
    private String cabinClass;
    private String seatType;
    private Boolean isAvailable;
    private Boolean isTatkal;
    private BigDecimal priceModifier;
}
