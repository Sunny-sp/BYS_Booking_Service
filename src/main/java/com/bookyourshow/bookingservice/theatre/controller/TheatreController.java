package com.bookyourshow.bookingservice.theatre.controller;

import com.bookyourshow.bookingservice.common.response.ApiResponse;

import com.bookyourshow.bookingservice.theatre.dto.request.CreateTheatreRequest;
import com.bookyourshow.bookingservice.theatre.dto.request.UpdateTheatreRequest;
import com.bookyourshow.bookingservice.theatre.dto.response.TheatreResponse;
import com.bookyourshow.bookingservice.theatre.service.TheatreService;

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
@RequestMapping("/theatres")
public class TheatreController {

    private final TheatreService theatreService;

    public TheatreController(TheatreService theatreService) {
        this.theatreService = theatreService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<ApiResponse<Page<TheatreResponse>>> getTheatres(
            @PageableDefault(
                    size = 10,
                    sort = "id",
                    direction = Sort.Direction.ASC
            )
            Pageable pageable
    ) {
        Page<TheatreResponse> theatres =
                theatreService.getTheatres(pageable);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Theatres fetched successfully",
                        theatres
                )
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TheatreResponse>> addTheatre(
            @Valid @RequestBody CreateTheatreRequest request
    ) {
        TheatreResponse theatre =
                theatreService.addTheatre(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        new ApiResponse<>(
                                "Theatre added successfully",
                                theatre
                        )
                );
    }

    @PatchMapping("/{theatreId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TheatreResponse>> updateTheatre(
            @PathVariable Long theatreId,
            @RequestBody UpdateTheatreRequest request
    ) {
        TheatreResponse theatre =
                theatreService.updateTheatre(theatreId, request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Theatre updated successfully",
                        theatre
                )
        );
    }

    @DeleteMapping("/{theatreId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTheatre(
            @PathVariable Long theatreId
    ) {
        theatreService.deleteTheatre(theatreId);

        return ResponseEntity.noContent().build();
    }
}