package com.bookyourshow.bookingservice.booking.controller;

import com.bookyourshow.bookingservice.auth.security.AuthenticatedUser;
import com.bookyourshow.bookingservice.booking.dto.request.CreateBookingRequest;
import com.bookyourshow.bookingservice.booking.dto.response.BookingResponse;
import com.bookyourshow.bookingservice.booking.dto.response.MyBookingResponse;
import com.bookyourshow.bookingservice.booking.service.BookingService;
import com.bookyourshow.bookingservice.common.response.ApiResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private static final Logger log = LoggerFactory.getLogger(BookingController.class);
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<Page<MyBookingResponse>>> getMyBookings(
            Authentication authentication,
            @PageableDefault(
                    size = 10,
                    sort = "id",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {

        AuthenticatedUser authenticatedUser =
                (AuthenticatedUser) authentication.getPrincipal();
        log.info("authenticatedUser={}",authenticatedUser);
        log.info("authenticatedUser={}",authenticatedUser);
//        log.info("authenticatedUser={}",authenticatedUser);
        Long userId = authenticatedUser.userId();

        Page<MyBookingResponse> bookings =
                bookingService.getMyBookings(userId, pageable);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Bookings fetched successfully",
                        bookings
                )
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<BookingResponse>> addBooking(
            Authentication authentication,
            @Valid @RequestBody CreateBookingRequest request
    ) {

        AuthenticatedUser authenticatedUser =
                (AuthenticatedUser) authentication.getPrincipal();

        Long userId = authenticatedUser.userId();

        BookingResponse booking =
                bookingService.addBooking(request, userId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        new ApiResponse<>(
                                "Booking created successfully",
                                booking
                        )
                );
    }

    @PatchMapping("/{bookingId}/cancel")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(
            Authentication authentication,
            @PathVariable Long bookingId
    ) {
        AuthenticatedUser authenticatedUser =
                (AuthenticatedUser) authentication.getPrincipal();

        Long userId = authenticatedUser.userId();

        BookingResponse booking =
                bookingService.cancelBooking(bookingId, userId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Booking cancelled successfully",
                        booking
                )
        );
    }
    @GetMapping("/internal/{bookingId}")
    public BookingResponse getBookingInternal(
            @PathVariable Long bookingId
    ) {
        return bookingService.getBookingInternal(bookingId);
    }
}