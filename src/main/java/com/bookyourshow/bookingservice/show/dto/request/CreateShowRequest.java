package com.bookyourshow.bookingservice.show.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record CreateShowRequest(

        @NotNull
        Long movieId,

        @NotNull
        Long theatreId,

        @NotNull
        LocalDate showDate,

        @NotNull
        LocalTime startTime,

        @NotNull
        @Positive
        Integer capacity,

        @NotNull
        @DecimalMin("0.00")
        BigDecimal ticketPrice
) {
}