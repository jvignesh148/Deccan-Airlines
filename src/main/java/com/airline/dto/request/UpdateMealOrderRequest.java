package com.airline.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UpdateMealOrderRequest {
    private Long mealItemId;
    @Min(1) @Max(5) private Integer quantity;
    @Size(max = 500) private String specialInstructions;
}
