package com.bookyourshow.bookingservice.theatre.dto.request;

public record UpdateTheatreRequest(
        String name,
        String address,
        String city,
        String state,
        String country,
        String pincode
) {
}