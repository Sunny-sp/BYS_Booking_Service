package com.bookyourshow.bookingservice.show.repository;

import com.bookyourshow.bookingservice.show.model.Show;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ShowRepository extends JpaRepository<Show, Long> {
    @Override
    @EntityGraph(attributePaths = {"movie", "theatre"})
    Page<Show> findAll(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s
            FROM Show s
            WHERE s.id = :showId
            """)
    Optional<Show> findByIdForUpdate(
            @Param("showId") Long showId
    );
}