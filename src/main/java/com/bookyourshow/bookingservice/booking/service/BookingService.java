package com.bookyourshow.bookingservice.booking.service;

import com.bookyourshow.bookingservice.UserClient;
import com.bookyourshow.bookingservice.booking.dto.request.CreateBookingRequest;
import com.bookyourshow.bookingservice.booking.dto.response.BookingResponse;
import com.bookyourshow.bookingservice.booking.dto.response.MyBookingResponse;
import com.bookyourshow.bookingservice.booking.model.Booking;
import com.bookyourshow.bookingservice.booking.model.BookingStatus;
import com.bookyourshow.bookingservice.booking.repository.BookingRepository;
import com.bookyourshow.bookingservice.exception.UserNotFoundException;
import com.bookyourshow.bookingservice.show.model.Show;
import com.bookyourshow.bookingservice.show.repository.ShowRepository;
import com.bookyourshow.bookingservice.user.dto.UserResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {
    private static final Logger log = LoggerFactory.getLogger(BookingService.class);
    private final UserClient userClient;
    private final BookingRepository bookingRepository;
    private final ShowRepository showRepository;

    public BookingService(
            BookingRepository bookingRepository,
            ShowRepository showRepository,
            UserClient userClient
    ) {
        this.bookingRepository = bookingRepository;
        this.showRepository = showRepository;
        this.userClient = userClient;
    }

    private BookingResponse toBookingResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getUserId(),
                booking.getShow().getId(),
                booking.getTicketCount(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getCreatedAt()
        );
    }

    private MyBookingResponse toMyBookingResponse(
            Booking booking,
            UserResponse user
    ) {
        return new MyBookingResponse(
                booking.getId(),
                booking.getUserId(),
                booking.getShow().getId(),
                booking.getTicketCount(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getCreatedAt(),
                user
        );
    }

    public Page<MyBookingResponse> getMyBookings(
            Long userId,
            Pageable pageable
    ) {
        UserResponse user =
                userClient.getUserById(userId);
        log.info("\n\n\n\nuser={}" + user + "\n\n");
        log.info("\n\n\n\nuser={}" + user + "\n\n");
        return bookingRepository
                .findByUserId(userId, pageable)
                .map(booking -> toMyBookingResponse(booking, user));
    }

    @Transactional
    public BookingResponse addBooking(
            CreateBookingRequest request,
            Long userId
    ) {
        /*
         * Lock the Show row before checking capacity.
         *
         * This prevents concurrent booking transactions
         * from both seeing the same remaining capacity.
         */
        Show show = showRepository.findByIdForUpdate(request.showId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Show not found"
                        )
                );

        LocalDateTime showDateTime = LocalDateTime.of(
                show.getShowDate(),
                show.getStartTime()
        );

        if (!showDateTime.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot book a show that has already started"
            );
        }

        long bookedTickets =
                bookingRepository.getBookedTicketCount(
                        show.getId(),
                        List.of(
                                BookingStatus.PENDING,
                                BookingStatus.CONFIRMED
                        )
                );

        long remainingTickets =
                show.getCapacity() - bookedTickets;

        if (request.ticketCount() > remainingTickets) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Not enough tickets available"
            );
        }

        BigDecimal totalAmount =
                show.getTicketPrice()
                        .multiply(
                                BigDecimal.valueOf(request.ticketCount())
                        );

        Booking booking = new Booking(
                userId,
                show,
                request.ticketCount(),
                totalAmount,
                BookingStatus.PENDING
        );

        Booking savedBooking =
                bookingRepository.save(booking);

        return toBookingResponse(savedBooking);
    }

    @Transactional
    public BookingResponse cancelBooking(
            Long bookingId,
            Long userId
    ) {

        Booking booking = bookingRepository
                .findByIdAndUserId(bookingId, userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Booking not found"
                        )
                );

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Booking is already cancelled"
            );
        }

        /*
         * Lock the Show row so booking/cancellation
         * cannot modify capacity concurrently.
         */
        Show show = showRepository.findByIdForUpdate(
                booking.getShow().getId()
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Show not found"
                )
        );

        LocalDateTime showDateTime = LocalDateTime.of(
                show.getShowDate(),
                show.getStartTime()
        );

        if (!showDateTime.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot cancel booking after the show has started"
            );
        }

        booking.setStatus(BookingStatus.CANCELLED);

        return toBookingResponse(booking);
    }
    public BookingResponse getBookingInternal(
            Long bookingId
    ) {
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Booking not found"
                        )
                );

        return toBookingResponse(booking);
    }


    @Transactional
    public void confirmBooking(Long bookingId) {

//        throw new UserNotFoundException("aasasa");

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Booking not found"
                        )
                );

        // Idempotency:
        // If already confirmed, don't process again.
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return;
        }

        // Only pending bookings can be confirmed.
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Booking cannot be confirmed from status: "
                            + booking.getStatus()
            );
        }

        booking.setStatus(BookingStatus.CONFIRMED);

        bookingRepository.save(booking);
    }
}