package com.airline.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

@Data
public class TatkalBookingRequest {
    private Long userId;

    @NotNull
    private Long flightId;

    @NotEmpty
    @Valid
    private List<TatkalPassengerRequest> passengers;
}