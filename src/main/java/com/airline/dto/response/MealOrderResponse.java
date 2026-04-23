package com.airline.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
@Builder
public class MealOrderResponse {
    private Long orderId;
    private Long bookingId;
    private Long passengerId;
    private String passengerName;
    private MealItemResponse mealItem;
    private Integer quantity;
    private BigDecimal totalPrice;
    private String specialInstructions;
    private String status;
    private LocalDateTime createdAt;
}
