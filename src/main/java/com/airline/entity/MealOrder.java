package com.airline.entity;


import com.airline.enums.MealOrderStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "meal_orders", indexes = {
        @Index(name = "idx_meal_booking", columnList = "bookingId"),
        @Index(name = "idx_meal_passenger", columnList = "passengerId")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    @Column(nullable = false)
    private Long bookingId;

    @Column(nullable = false)
    private Long passengerId;

    @Column(nullable = false, length = 100)
    private String passengerName;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "meal_item_id", nullable = false)
    private MealItem mealItem;

    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 1;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal totalPrice;

    @Column(length = 500)
    private String specialInstructions;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private MealOrderStatus status = MealOrderStatus.CONFIRMED;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
