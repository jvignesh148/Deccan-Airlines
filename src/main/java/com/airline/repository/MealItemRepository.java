package com.airline.repository;

import com.airline.entity.MealItem;
import com.airline.enums.MealType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MealItemRepository extends JpaRepository<MealItem, Long> {
    List<MealItem> findByIsAvailableTrue();
    List<MealItem> findByMealTypeAndIsAvailableTrue(MealType type);
}