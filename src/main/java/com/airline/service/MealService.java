package com.airline.service;

import com.airline.dto.request.*;
import com.airline.dto.response.*;
import com.airline.entity.*;
import com.airline.enums.*;
import com.airline.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MealService {
    private final MealItemRepository itemRepo;
    private final MealOrderRepository orderRepo;

    @Transactional(readOnly = true)
    public List<MealItemResponse> getMenu(String type) {
        List<MealItem> items = (type != null && !type.isBlank())
                ? itemRepo.findByMealTypeAndIsAvailableTrue(MealType.valueOf(type.toUpperCase()))
                : itemRepo.findByIsAvailableTrue();
        return items.stream().map(this::mapItem).collect(Collectors.toList());
    }

    public MealOrderResponse createOrder(CreateMealOrderRequest req) {
        MealItem item = itemRepo.findById(req.getMealItemId()).orElseThrow(() -> new RuntimeException("Meal not found"));
        if (!item.getIsAvailable()) throw new RuntimeException("Meal not available");
        BigDecimal total = item.getPrice().multiply(BigDecimal.valueOf(req.getQuantity())).setScale(2, RoundingMode.HALF_UP);
        MealOrder order = MealOrder.builder().bookingId(req.getBookingId()).passengerId(req.getPassengerId())
                .passengerName(req.getPassengerName()).mealItem(item).quantity(req.getQuantity())
                .totalPrice(total).specialInstructions(req.getSpecialInstructions()).build();
        orderRepo.save(order);
        return mapOrder(order);
    }

    public MealOrderResponse updateOrder(Long id, UpdateMealOrderRequest req) {
        MealOrder o = orderRepo.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
        if (o.getStatus() == MealOrderStatus.CANCELLED) throw new RuntimeException("Cannot update cancelled order");
        if (req.getMealItemId() != null) o.setMealItem(itemRepo.findById(req.getMealItemId()).orElseThrow(() -> new RuntimeException("Meal not found")));
        if (req.getQuantity() != null) o.setQuantity(req.getQuantity());
        if (req.getSpecialInstructions() != null) o.setSpecialInstructions(req.getSpecialInstructions());
        o.setTotalPrice(o.getMealItem().getPrice().multiply(BigDecimal.valueOf(o.getQuantity())).setScale(2, RoundingMode.HALF_UP));
        o.setStatus(MealOrderStatus.MODIFIED); orderRepo.save(o);
        return mapOrder(o);
    }

    public void cancelOrder(Long id) {
        MealOrder o = orderRepo.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
        o.setStatus(MealOrderStatus.CANCELLED); orderRepo.save(o);
    }

    @Transactional(readOnly = true)
    public List<MealOrderResponse> getByBooking(Long bookingId) {
        return orderRepo.findByBookingIdAndStatusNot(bookingId, MealOrderStatus.CANCELLED).stream().map(this::mapOrder).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MealOrderResponse> getByPassenger(Long passengerId) {
        return orderRepo.findByPassengerIdAndStatusNot(passengerId, MealOrderStatus.CANCELLED).stream().map(this::mapOrder).collect(Collectors.toList());
    }

    private MealItemResponse mapItem(MealItem i) {
        return MealItemResponse.builder().mealItemId(i.getMealItemId()).name(i.getName()).description(i.getDescription())
                .mealType(i.getMealType().name()).price(i.getPrice()).allergens(i.getAllergens()).build();
    }
    private MealOrderResponse mapOrder(MealOrder o) {
        return MealOrderResponse.builder().orderId(o.getOrderId()).bookingId(o.getBookingId())
                .passengerId(o.getPassengerId()).passengerName(o.getPassengerName()).mealItem(mapItem(o.getMealItem()))
                .quantity(o.getQuantity()).totalPrice(o.getTotalPrice()).specialInstructions(o.getSpecialInstructions())
                .status(o.getStatus().name()).createdAt(o.getCreatedAt()).build();
    }
}
