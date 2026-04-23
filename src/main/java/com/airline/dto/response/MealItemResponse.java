package com.airline.dto.response;

import lombok.*;
import java.math.BigDecimal;
@Data
@Builder
public class MealItemResponse {
    private Long mealItemId;
    private String name;
    private String description;
    private String mealType;
    private BigDecimal price;
    private String allergens;
}