package com.bookyourshow.bookingservice.booking.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateBookingRequest(
        @NotNull
        Long showId,

        @NotNull
        @Positive
        Integer ticketCount
) {
}