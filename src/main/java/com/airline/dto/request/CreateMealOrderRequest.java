package com.airline.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateMealOrderRequest {
    @NotNull private Long bookingId;
    @NotNull private Long passengerId;
    @NotBlank private String passengerName;
    @NotNull private Long mealItemId;
    @Min(1) @Max(5) private Integer quantity = 1;
    @Size(max = 500) private String specialInstructions;
}

