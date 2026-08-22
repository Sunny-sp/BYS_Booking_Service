package com.bookyourshow.bookingservice.movie.service;

import com.bookyourshow.bookingservice.movie.dto.request.CreateMovieRequest;
import com.bookyourshow.bookingservice.movie.dto.request.UpdateMovieRequest;
import com.bookyourshow.bookingservice.movie.dto.response.MovieResponse;
import com.bookyourshow.bookingservice.movie.model.Movie;
import com.bookyourshow.bookingservice.movie.repository.MovieRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MovieService {
    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    private MovieResponse toMovieResponse(Movie movie) {
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getThumbnailUrl(),
                movie.getBannerUrl()
        );
    }

    public Page<MovieResponse> getMovies(Pageable pageable) {
        return movieRepository.findAll(pageable)
                .map(this::toMovieResponse);
    }

    @Transactional
    public MovieResponse addMovie(CreateMovieRequest req) {

        Movie movie = new Movie(
                req.title(),
                req.thumbnailUrl(),
                req.bannerUrl()
        );

        Movie savedMovie = movieRepository.save(movie);

        return toMovieResponse(savedMovie);
    }

    @Transactional
    public MovieResponse updateMovie(
            Long movieId,
            UpdateMovieRequest request
    ) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Movie not found"
                        )
                );

        if (request.title() != null) {
            movie.setTitle(request.title());
        }

        if (request.thumbnailUrl() != null) {
            movie.setThumbnailUrl(request.thumbnailUrl());
        }

        if (request.bannerUrl() != null) {
            movie.setBannerUrl(request.bannerUrl());
        }

        return toMovieResponse(movie);
    }

    @Transactional
    public void deleteMovie(Long movieId) {

        if (!movieRepository.existsById(movieId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Movie not found"
            );
        }

        movieRepository.deleteById(movieId);
    }
}