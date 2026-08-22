package com.bookyourshow.bookingservice.theatre.service;

import com.bookyourshow.bookingservice.theatre.dto.request.CreateTheatreRequest;
import com.bookyourshow.bookingservice.theatre.dto.request.UpdateTheatreRequest;
import com.bookyourshow.bookingservice.theatre.dto.response.TheatreResponse;
import com.bookyourshow.bookingservice.theatre.model.Theatre;
import com.bookyourshow.bookingservice.theatre.repository.TheatreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TheatreService {

    private final TheatreRepository theatreRepository;

    public TheatreService(TheatreRepository
                                  theatreRepository) {
        this.theatreRepository = theatreRepository;
    }

    private TheatreResponse toTheatreResponse(Theatre theatre) {
        return new TheatreResponse(
                theatre.getId(),
                theatre.getName(),
                theatre.getAddress(),
                theatre.getCity(),
                theatre.getState(),
                theatre.getCountry(),
                theatre.getPincode()
        );
    }

    public Page<TheatreResponse> getTheatres(Pageable pageable) {
        return theatreRepository.findAll(pageable)
                .map(this::toTheatreResponse);
    }

    @Transactional
    public TheatreResponse addTheatre(CreateTheatreRequest request) {

        Theatre theatre = new Theatre(
                request.name(),
                request.address(),
                request.city(),
                request.state(),
                request.country(),
                request.pincode()
        );

        Theatre savedTheatre = theatreRepository.save(theatre);

        return toTheatreResponse(savedTheatre);
    }

    @Transactional
    public TheatreResponse updateTheatre(
            Long theatreId,
            UpdateTheatreRequest request
    ) {
        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Theatre not found"
                        )
                );

        if (request.name() != null) {
            theatre.setName(request.name());
        }

        if (request.address() != null) {
            theatre.setAddress(request.address());
        }

        if (request.city() != null) {
            theatre.setCity(request.city());
        }

        if (request.state() != null) {
            theatre.setState(request.state());
        }

        if (request.country() != null) {
            theatre.setCountry(request.country());
        }

        if (request.pincode() != null) {
            theatre.setPincode(request.pincode());
        }

        return toTheatreResponse(theatre);
    }

    @Transactional
    public void deleteTheatre(Long theatreId) {

        if (!theatreRepository.existsById(theatreId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Theatre not found"
            );
        }

        theatreRepository.deleteById(theatreId);
    }
}