package com.bookyourshow.bookingservice.show.service;

import com.bookyourshow.bookingservice.movie.model.Movie;
import com.bookyourshow.bookingservice.movie.repository.MovieRepository;
import com.bookyourshow.bookingservice.show.dto.request.CreateShowRequest;
import com.bookyourshow.bookingservice.show.dto.request.UpdateShowRequest;
import com.bookyourshow.bookingservice.show.dto.response.ShowResponse;
import com.bookyourshow.bookingservice.show.model.Show;
import com.bookyourshow.bookingservice.show.repository.ShowRepository;
import com.bookyourshow.bookingservice.theatre.model.Theatre;
import com.bookyourshow.bookingservice.theatre.repository.TheatreRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ShowService {

    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;

    public ShowService(
            ShowRepository showRepository,
            MovieRepository movieRepository,
            TheatreRepository theatreRepository
    ) {
        this.showRepository = showRepository;
        this.movieRepository = movieRepository;
        this.theatreRepository = theatreRepository;
    }

    private ShowResponse toShowResponse(Show show) {
        return new ShowResponse(
                show.getId(),
                show.getMovie().getId(),
                show.getMovie().getTitle(),
                show.getTheatre().getId(),
                show.getTheatre().getName(),
                show.getShowDate(),
                show.getStartTime(),
                show.getCapacity(),
                show.getTicketPrice()
        );
    }

    public Page<ShowResponse> getShows(Pageable pageable) {
        return showRepository.findAll(pageable)
                .map(this::toShowResponse);
    }

    @Transactional
    public ShowResponse addShow(CreateShowRequest request) {

        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Movie not found"
                        )
                );

        Theatre theatre = theatreRepository.findById(request.theatreId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Theatre not found"
                        )
                );

        Show show = new Show(
                movie,
                theatre,
                request.showDate(),
                request.startTime(),
                request.capacity(),
                request.ticketPrice()
        );

        try {
            Show savedShow = showRepository.save(show);
            return toShowResponse(savedShow);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A show already exists at this theatre, date and time");
        }
    }

    @Transactional
    public ShowResponse updateShow(
            Long showId,
            UpdateShowRequest request
    ) {

        Show show = showRepository.findById(showId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Show not found"
                        )
                );

        if (request.showDate() != null) {
            show.setShowDate(request.showDate());
        }

        if (request.startTime() != null) {
            show.setStartTime(request.startTime());
        }

        if (request.ticketPrice() != null) {
            show.setTicketPrice(request.ticketPrice());
        }

        if (request.capacity() != null) {
            show.setCapacity(request.capacity());
        }

        return toShowResponse(show);
    }

    @Transactional
    public void deleteShow(Long showId) {

        if (!showRepository.existsById(showId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Show not found"
            );
        }

        showRepository.deleteById(showId);
    }
}