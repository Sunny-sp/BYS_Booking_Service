package com.bookyourshow.bookingservice.auth.security;

public record AuthenticatedUser(
        Long userId,
        String email
) {
}