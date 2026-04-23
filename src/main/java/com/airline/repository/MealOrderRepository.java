package com.airline.repository;

import com.airline.entity.MealOrder;
import com.airline.enums.MealOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MealOrderRepository extends JpaRepository<MealOrder, Long> {
    List<MealOrder> findByBookingIdAndStatusNot(Long bookingId, MealOrderStatus status);
    List<MealOrder> findByPassengerIdAndStatusNot(Long passengerId, MealOrderStatus status);
}

