package com.bookyourshow.bookingservice.movie.dto.request;

public record UpdateMovieRequest(
        String title,
        String thumbnailUrl,
        String bannerUrl
) {
}