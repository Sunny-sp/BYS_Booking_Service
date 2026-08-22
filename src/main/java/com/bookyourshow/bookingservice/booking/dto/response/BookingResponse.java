package com.bookyourshow.bookingservice.booking.dto.response;

import com.bookyourshow.bookingservice.booking.model.BookingStatus;
import com.bookyourshow.bookingservice.user.dto.UserResponse;

import java.math.BigDecimal;
import java.time.Instant;

public record BookingResponse(
        Long id,
        Long userId,
        Long showId,
        Integer ticketCount,
        BigDecimal totalAmount,
        BookingStatus status,
        Instant createdAt
) {
}