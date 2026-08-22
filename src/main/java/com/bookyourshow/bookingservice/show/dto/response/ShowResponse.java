package com.bookyourshow.bookingservice.show.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record ShowResponse(
        Long id,
        Long movieId,
        String movieTitle,
        Long theatreId,
        String theatreName,
        LocalDate showDate,
        LocalTime startTime,
        Integer capacity,
        BigDecimal ticketPrice
) {
}