package com.bookyourshow.bookingservice.show.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record UpdateShowRequest(
        LocalDate showDate,
        LocalTime startTime,

        @Positive
        Integer capacity,

        @DecimalMin("0.00")
        BigDecimal ticketPrice
) {
}