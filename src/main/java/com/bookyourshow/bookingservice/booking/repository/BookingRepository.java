package com.bookyourshow.bookingservice.booking.repository;

import com.bookyourshow.bookingservice.booking.model.Booking;
import com.bookyourshow.bookingservice.booking.model.BookingStatus;
import io.micrometer.observation.ObservationFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("""
        SELECT COALESCE(SUM(b.ticketCount), 0)
        FROM Booking b
        WHERE b.show.id = :showId
        AND b.status IN :statuses
        """)
    long getBookedTicketCount(
            @Param("showId") Long showId,
            @Param("statuses") Collection<BookingStatus> statuses
    );

    Optional<Booking> findByIdAndUserId(Long bookingId, Long userId);

    Page<Booking> findByUserId(Long userId, Pageable pageable);

    Optional<Booking> findById(Long id);
}