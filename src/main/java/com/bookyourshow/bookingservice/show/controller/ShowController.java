package com.bookyourshow.bookingservice.show.controller;

import com.bookyourshow.bookingservice.common.response.ApiResponse;
import com.bookyourshow.bookingservice.show.dto.request.CreateShowRequest;
import com.bookyourshow.bookingservice.show.dto.request.UpdateShowRequest;
import com.bookyourshow.bookingservice.show.dto.response.ShowResponse;
import com.bookyourshow.bookingservice.show.service.ShowService;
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
@RequestMapping("/shows")
public class ShowController {

    private final ShowService showService;

    public ShowController(ShowService showService) {
        this.showService = showService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Page<ShowResponse>>> getShows(
            @PageableDefault(
                    size = 10,
                    sort = "id",
                    direction = Sort.Direction.ASC
            )
            Pageable pageable
    ) {
        Page<ShowResponse> shows =
                showService.getShows(pageable);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Shows fetched successfully",
                        shows
                )
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ShowResponse>> addShow(
            @Valid @RequestBody CreateShowRequest request
    ) {
        ShowResponse show =
                showService.addShow(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        new ApiResponse<>(
                                "Show added successfully",
                                show
                        )
                );
    }

    @PatchMapping("/{showId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ShowResponse>> updateShow(
            @PathVariable Long showId,
            @RequestBody UpdateShowRequest request
    ) {
        ShowResponse show =
                showService.updateShow(showId, request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Show updated successfully",
                        show
                )
        );
    }

    @DeleteMapping("/{showId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteShow(
            @PathVariable Long showId
    ) {
        showService.deleteShow(showId);

        return ResponseEntity.noContent().build();
    }
}