package com.bookyourshow.bookingservice.movie.dto.response;

public record MovieResponse(
        Long id,
        String title,
        String thumbnailUrl,
        String bannerUrl
) {
}