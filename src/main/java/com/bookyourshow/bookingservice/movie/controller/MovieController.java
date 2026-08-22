package com.bookyourshow.bookingservice.movie.controller;

import com.bookyourshow.bookingservice.common.response.ApiResponse;
import com.bookyourshow.bookingservice.movie.dto.request.CreateMovieRequest;
import com.bookyourshow.bookingservice.movie.dto.request.UpdateMovieRequest;
import com.bookyourshow.bookingservice.movie.dto.response.MovieResponse;
import com.bookyourshow.bookingservice.movie.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Page<MovieResponse>>> getMovies(
            @PageableDefault(
                    size = 10,
                    sort = "id",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {
        Page<MovieResponse> movies = movieService.getMovies(pageable);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Movies fetched successfully",
                        movies
                )
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MovieResponse>> addMovie(
            @Valid @RequestBody CreateMovieRequest req
            ) {
        MovieResponse movie = movieService.addMovie(req);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        new ApiResponse<>(
                                "Movie added successfully",
                                movie
                        )
                );
    }

    @PatchMapping("/{movieId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MovieResponse>> updateMovie(
            @PathVariable Long movieId,
            @RequestBody UpdateMovieRequest request
    ) {
        MovieResponse movie = movieService.updateMovie(
                movieId,
                request
        );

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Movie updated successfully",
                        movie
                )
        );
    }

    @DeleteMapping("/{movieId}")
@PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteMovie(
            @PathVariable Long movieId
    ) {
        movieService.deleteMovie(movieId);

        return ResponseEntity.noContent().build();
    }
}