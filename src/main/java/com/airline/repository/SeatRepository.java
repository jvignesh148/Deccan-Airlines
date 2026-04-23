package com.airline.repository;

import com.airline.entity.Seat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByFlightIdAndIsAvailableTrueAndIsTatkalFalse(Long flightId);
    List<Seat> findByFlightIdAndIsAvailableTrueAndIsTatkalTrue(Long flightId);

    Optional<Seat> findBySeatIdAndIsAvailableTrue(Long seatId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.flightId = :fid AND s.isTatkal = true " +
            "AND s.isAvailable = true ORDER BY s.seatId")
    List<Seat> findTatkalSeatsWithLock(@Param("fid") Long flightId);

    @Modifying
    @Query("UPDATE Seat s SET s.isAvailable = :av WHERE s.seatId = :id")
    void updateAvailability(@Param("id") Long seatId, @Param("av") boolean available);
}

