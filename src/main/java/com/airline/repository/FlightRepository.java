package com.airline.repository;

import com.airline.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface FlightRepository extends JpaRepository<Flight, Long> {
    @Query("SELECT f FROM Flight f WHERE f.originCode = :o AND f.destCode = :d " +
            "AND f.departureTime BETWEEN :s AND :e AND f.availableSeats >= :p AND f.status = 'SCHEDULED' " +
            "ORDER BY f.departureTime")
    List<Flight> searchFlights(@Param("o") String origin, @Param("d") String dest,
                               @Param("s") LocalDateTime start, @Param("e") LocalDateTime end,
                               @Param("p") int pax);
}

