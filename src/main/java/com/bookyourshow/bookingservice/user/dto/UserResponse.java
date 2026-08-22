package com.bookyourshow.bookingservice.user.dto;

public record UserResponse(
        Long id,
        String name,
        String email
) {
}