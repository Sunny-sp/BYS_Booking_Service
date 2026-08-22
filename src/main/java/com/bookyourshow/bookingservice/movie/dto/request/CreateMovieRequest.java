package com.bookyourshow.bookingservice.movie.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateMovieRequest(
        @NotBlank String title,
        @NotBlank String thumbnailUrl,
        @NotBlank String bannerUrl
) {
}