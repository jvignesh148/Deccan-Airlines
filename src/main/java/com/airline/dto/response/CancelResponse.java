package com.airline.dto.response;

import lombok.*;
import java.math.BigDecimal;
@Data
@Builder
public class CancelResponse {
    private Long bookingId;
    private String pnr;
    private String status;
    private BigDecimal originalFare;
    private BigDecimal cancellationCharge;
    private BigDecimal refundAmount;
    private String refundPolicy;
}

