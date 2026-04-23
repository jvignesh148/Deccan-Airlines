package com.airline.service;

import com.airline.dto.request.*;
import com.airline.dto.response.*;
import com.airline.entity.*;
import com.airline.enums.*;
import com.airline.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BookingService {
    private final BookingRepository bookingRepo;
    private final FlightRepository flightRepo;
    private final SeatRepository seatRepo;
    private final PassengerRepository paxRepo;
    private final PaymentRepository paymentRepo;

    public BookingResponse createBooking(CreateBookingRequest req) {
        Flight flight = flightRepo.findById(req.getFlightId()).orElseThrow(() -> new RuntimeException("Flight not found"));
        if (flight.getAvailableSeats() < req.getPassengers().size())
            throw new RuntimeException("Only " + flight.getAvailableSeats() + " seats available");

        BigDecimal totalFare = BigDecimal.ZERO;
        List<Seat> locked = new ArrayList<>();
        for (PassengerRequest p : req.getPassengers()) {
            Seat seat = seatRepo.findBySeatIdAndIsAvailableTrue(p.getSeatId())
                    .orElseThrow(() -> new RuntimeException("Seat not available: " + p.getSeatId()));
            seat.setIsAvailable(false); seatRepo.save(seat); locked.add(seat);
            totalFare = totalFare.add(flight.getBaseFare().multiply(seat.getPriceModifier()).setScale(2, RoundingMode.HALF_UP));
        }

        flight.setAvailableSeats(flight.getAvailableSeats() - req.getPassengers().size()); flightRepo.save(flight);

        Booking booking = Booking.builder().pnr(generatePnr("R")).userId(req.getUserId()).flightId(req.getFlightId())
                .bookingType(BookingType.REGULAR).totalPassengers(req.getPassengers().size()).totalFare(totalFare).build();
        bookingRepo.save(booking);

        for (int i = 0; i < req.getPassengers().size(); i++) {
            PassengerRequest pr = req.getPassengers().get(i);
            paxRepo.save(Passenger.builder().booking(booking).seatId(locked.get(i).getSeatId())
                    .firstName(pr.getFirstName()).lastName(pr.getLastName()).age(pr.getAge())
                    .gender(pr.getGender()).passportNumber(pr.getPassportNumber()).build());
        }
        return mapBooking(booking, flight);
    }

    public BookingResponse confirmPayment(PaymentRequest req) {
        Booking b = bookingRepo.findById(req.getBookingId()).orElseThrow(() -> new RuntimeException("Booking not found"));
        if (b.getStatus() != BookingStatus.PENDING) throw new RuntimeException("Booking not PENDING");
        paymentRepo.save(Payment.builder().bookingId(b.getBookingId()).amount(b.getTotalFare())
                .paymentMethod(req.getPaymentMethod()).transactionId(req.getTransactionId())
                .status(PaymentStatus.SUCCESS).paidAt(LocalDateTime.now()).build());
        b.setStatus(BookingStatus.CONFIRMED); bookingRepo.save(b);
        Flight f = flightRepo.findById(b.getFlightId()).orElse(null);
        return mapBooking(b, f);
    }

    @Transactional(readOnly = true)
    public BookingResponse getByPnr(String pnr) {
        Booking b = bookingRepo.findByPnr(pnr.toUpperCase()).orElseThrow(() -> new RuntimeException("Booking not found"));
        Flight f = flightRepo.findById(b.getFlightId()).orElse(null);
        return mapBooking(b, f);
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> getUserBookings(Long userId, Pageable pg) {
        return bookingRepo.findByUserIdOrderByBookedAtDesc(userId, pg).map(b -> {
            Flight f = flightRepo.findById(b.getFlightId()).orElse(null); return mapBooking(b, f);
        });
    }

    public CancelResponse cancelBooking(CancelBookingRequest req) {
        Booking b = bookingRepo.findById(req.getBookingId()).orElseThrow(() -> new RuntimeException("Booking not found"));
        if (b.getStatus() == BookingStatus.CANCELLED) throw new RuntimeException("Already cancelled");

        Flight flight = flightRepo.findById(b.getFlightId()).orElseThrow(() -> new RuntimeException("Flight not found"));

        // Tatkal = non-refundable
        if (b.getBookingType() == BookingType.TATKAL) {
            releaseSeats(b, flight, true);
            b.setStatus(BookingStatus.CANCELLED); bookingRepo.save(b);
            return CancelResponse.builder().bookingId(b.getBookingId()).pnr(b.getPnr()).status("CANCELLED")
                    .originalFare(b.getTotalFare()).cancellationCharge(b.getTotalFare())
                    .refundAmount(BigDecimal.ZERO).refundPolicy("Tatkal bookings are NON-REFUNDABLE").build();
        }

        // Regular refund policy
        long hours = ChronoUnit.HOURS.between(LocalDateTime.now(), flight.getDepartureTime());
        BigDecimal pct; String policy;
        if (hours > 72)      { pct = new BigDecimal("10"); policy = "10% charge (>72h)"; }
        else if (hours > 24) { pct = new BigDecimal("25"); policy = "25% charge (24-72h)"; }
        else if (hours > 4)  { pct = new BigDecimal("50"); policy = "50% charge (4-24h)"; }
        else                 { pct = new BigDecimal("100"); policy = "Non-refundable (<4h)"; }

        BigDecimal charge = b.getTotalFare().multiply(pct).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        BigDecimal refund = b.getTotalFare().subtract(charge);

        releaseSeats(b, flight, false);
        b.setStatus(BookingStatus.CANCELLED); bookingRepo.save(b);

        paymentRepo.findByBookingId(b.getBookingId()).ifPresent(p -> {
            if (refund.compareTo(BigDecimal.ZERO) > 0) { p.setStatus(PaymentStatus.REFUNDED); p.setRefundedAmount(refund); }
            paymentRepo.save(p);
        });

        return CancelResponse.builder().bookingId(b.getBookingId()).pnr(b.getPnr()).status("CANCELLED")
                .originalFare(b.getTotalFare()).cancellationCharge(charge).refundAmount(refund).refundPolicy(policy).build();
    }

    private void releaseSeats(Booking b, Flight flight, boolean isTatkal) {
        List<Passenger> pax = paxRepo.findByBookingBookingId(b.getBookingId());
        for (Passenger p : pax) seatRepo.updateAvailability(p.getSeatId(), true);
        if (isTatkal) flight.setAvailableTatkalSeats(flight.getAvailableTatkalSeats() + b.getTotalPassengers());
        else flight.setAvailableSeats(flight.getAvailableSeats() + b.getTotalPassengers());
        flightRepo.save(flight);
    }

    private BookingResponse mapBooking(Booking b, Flight f) {
        List<PassengerResponse> pax = paxRepo.findByBookingBookingId(b.getBookingId()).stream().map(p -> {
            Seat s = seatRepo.findById(p.getSeatId()).orElse(null);
            return PassengerResponse.builder().passengerId(p.getPassengerId())
                    .firstName(p.getFirstName()).lastName(p.getLastName()).age(p.getAge())
                    .seatNumber(s != null ? s.getSeatNumber() : null)
                    .cabinClass(s != null ? s.getCabinClass().name() : null).checkedIn(p.getCheckedIn()).build();
        }).collect(Collectors.toList());

        String refundPolicy = b.getBookingType() == BookingType.TATKAL ? "NON-REFUNDABLE" : "Tiered refund (10%-100%)";
        return BookingResponse.builder().bookingId(b.getBookingId()).pnr(b.getPnr()).userId(b.getUserId())
                .flightId(b.getFlightId()).flightNumber(f != null ? f.getFlightNumber() : null)
                .bookingType(b.getBookingType().name()).totalPassengers(b.getTotalPassengers())
                .totalFare(b.getTotalFare()).status(b.getStatus().name()).refundPolicy(refundPolicy)
                .passengers(pax).bookedAt(b.getBookedAt()).build();
    }

    static String generatePnr(String prefix) {
        String c = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"; SecureRandom r = new SecureRandom();
        StringBuilder sb = new StringBuilder(prefix);
        for (int i = 0; i < 5; i++) sb.append(c.charAt(r.nextInt(c.length())));
        return sb.toString();
    }

    @Transactional(readOnly = true)
    public BookingResponse getById(Long bookingId) {
        Booking b = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException(
                        "Booking not found: " + bookingId));
        Flight f = flightRepo.findById(b.getFlightId())
                .orElse(null);
        return mapBooking(b, f);
    }

    public CancelResponse cancelBookingById(Long bookingId) {
        CancelBookingRequest req = new CancelBookingRequest();
        req.setBookingId(bookingId);
        req.setReason("Cancelled by user");
        return cancelBooking(req);
    }
}