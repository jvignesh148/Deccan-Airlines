package com.airline.service;

import com.airline.dto.request.*;
import com.airline.dto.response.*;
import com.airline.entity.*;
import com.airline.enums.*;
import com.airline.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class TatkalService {
    private final FlightRepository flightRepo;
    private final SeatRepository seatRepo;
    private final BookingRepository bookingRepo;
    private final PassengerRepository paxRepo;
    private final PaymentRepository paymentRepo;

    @Value("${tatkal.window-open-hours}")
    private int windowOpen;

    @Value("${tatkal.window-close-hours}")
    private int windowClose;

    @Value("${tatkal.fare-multiplier}")
    private BigDecimal fareMultiplier;

    @Value("${tatkal.max-passengers-per-booking}")
    private int maxPax;

    public BookingResponse createTatkalBooking(TatkalBookingRequest req) {
        Flight flight = flightRepo.findById(req.getFlightId()).orElseThrow(() -> new RuntimeException("Flight not found"));
        validateWindow(flight);

        if (req.getPassengers().size() > maxPax)
            throw new RuntimeException("Max " + maxPax + " passengers per Tatkal booking");
        if (flight.getAvailableTatkalSeats() < req.getPassengers().size())
            throw new RuntimeException("Only " + flight.getAvailableTatkalSeats() + " Tatkal seats left");

        // Pessimistic lock — DB-level, no Redis needed
        List<Seat> available = seatRepo.findTatkalSeatsWithLock(req.getFlightId());
        if (available.size() < req.getPassengers().size())
            throw new RuntimeException("Not enough Tatkal seats. Try again.");

        BigDecimal totalFare = BigDecimal.ZERO;
        List<Seat> assigned = new ArrayList<>();
        for (int i = 0; i < req.getPassengers().size(); i++) {
            Seat seat = available.get(i);
            seat.setIsAvailable(false); seatRepo.save(seat); assigned.add(seat);
            BigDecimal seatFare = flight.getBaseFare().multiply(fareMultiplier)
                    .multiply(seat.getPriceModifier()).setScale(2, RoundingMode.HALF_UP);
            totalFare = totalFare.add(seatFare);
        }

        flight.setAvailableTatkalSeats(flight.getAvailableTatkalSeats() - req.getPassengers().size());
        flightRepo.save(flight);

        Booking booking = Booking.builder().pnr(BookingService.generatePnr("T")).userId(req.getUserId())
                .flightId(req.getFlightId()).bookingType(BookingType.TATKAL)
                .totalPassengers(req.getPassengers().size()).totalFare(totalFare).build();
        bookingRepo.save(booking);

        for (int i = 0; i < req.getPassengers().size(); i++) {
            TatkalPassengerRequest pr = req.getPassengers().get(i);
            paxRepo.save(Passenger.builder().booking(booking).seatId(assigned.get(i).getSeatId())
                    .firstName(pr.getFirstName()).lastName(pr.getLastName()).age(pr.getAge()).gender(pr.getGender()).build());
        }
        log.info("Tatkal booking: PNR={}, fare={}", booking.getPnr(), totalFare);
        return mapTatkal(booking, flight);
    }

    public BookingResponse confirmTatkalPayment(PaymentRequest req) {
        Booking b = bookingRepo.findById(req.getBookingId()).orElseThrow(() -> new RuntimeException("Booking not found"));
        if (b.getStatus() != BookingStatus.PENDING) throw new RuntimeException("Booking not PENDING");
        paymentRepo.save(Payment.builder().bookingId(b.getBookingId()).amount(b.getTotalFare())
                .paymentMethod(req.getPaymentMethod()).transactionId(req.getTransactionId())
                .status(PaymentStatus.SUCCESS).paidAt(LocalDateTime.now()).build());
        b.setStatus(BookingStatus.CONFIRMED); bookingRepo.save(b);
        Flight f = flightRepo.findById(b.getFlightId()).orElse(null);
        return mapTatkal(b, f);
    }

    private void validateWindow(Flight f) {
        long hours = ChronoUnit.HOURS.between(LocalDateTime.now(), f.getDepartureTime());
        if (hours > windowOpen) throw new RuntimeException("Tatkal not open yet. Opens " + windowOpen + "h before departure.");
        if (hours < windowClose) throw new RuntimeException("Tatkal closed. Closes " + windowClose + "h before departure.");
    }

    private BookingResponse mapTatkal(Booking b, Flight f) {
        List<PassengerResponse> pax = paxRepo.findByBookingBookingId(b.getBookingId()).stream().map(p -> {
            Seat s = seatRepo.findById(p.getSeatId()).orElse(null);
            return PassengerResponse.builder().passengerId(p.getPassengerId())
                    .firstName(p.getFirstName()).lastName(p.getLastName()).age(p.getAge())
                    .seatNumber(s != null ? s.getSeatNumber() : null)
                    .cabinClass(s != null ? s.getCabinClass().name() : null).checkedIn(p.getCheckedIn()).build();
        }).collect(Collectors.toList());
        return BookingResponse.builder().bookingId(b.getBookingId()).pnr(b.getPnr()).userId(b.getUserId())
                .flightId(b.getFlightId()).flightNumber(f != null ? f.getFlightNumber() : null)
                .bookingType("TATKAL").totalPassengers(b.getTotalPassengers()).totalFare(b.getTotalFare())
                .status(b.getStatus().name()).refundPolicy("NON-REFUNDABLE").passengers(pax).bookedAt(b.getBookedAt()).build();
    }
}
