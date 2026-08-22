package com.bookyourshow.bookingservice.theatre.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateTheatreRequest(
        @NotBlank String name,
        @NotBlank String address,
        @NotBlank String city,
        @NotBlank String state,
        @NotBlank String country,
        @NotBlank String pincode
) {
}