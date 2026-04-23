package com.airline.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CancelBookingRequest {
    @NotNull private Long bookingId;
    @NotBlank private String reason;
}
