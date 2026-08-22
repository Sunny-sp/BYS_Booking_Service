package com.bookyourshow.bookingservice.theatre.repository;


import com.bookyourshow.bookingservice.theatre.model.Theatre;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TheatreRepository extends JpaRepository<Theatre, Long> {
}