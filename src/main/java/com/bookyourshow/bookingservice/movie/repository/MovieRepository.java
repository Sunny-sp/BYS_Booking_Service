package com.bookyourshow.bookingservice.movie.repository;

import com.bookyourshow.bookingservice.movie.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovieRepository extends JpaRepository<Movie, Long> {
}