package com.bookyourshow.bookingservice.theatre.dto.response;

public record TheatreResponse(
        Long id,
        String name,
        String address,
        String city,
        String state,
        String country,
        String pincode
) {
}