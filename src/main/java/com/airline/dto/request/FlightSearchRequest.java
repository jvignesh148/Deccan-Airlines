package com.airline.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class FlightSearchRequest {
    @NotBlank private String origin;
    @NotBlank private String destination;
    @NotNull @FutureOrPresent private LocalDate travelDate;
    @Min(1) private int passengers = 1;
}
