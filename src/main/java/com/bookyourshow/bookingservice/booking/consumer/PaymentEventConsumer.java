package com.bookyourshow.bookingservice.booking.consumer;

import com.bookyourshow.bookingservice.booking.event.PaymentSuccessfulEvent;
import com.bookyourshow.bookingservice.booking.service.BookingService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {

    private final BookingService bookingService;

    public PaymentEventConsumer(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @KafkaListener(
            topics = "payment-successful",
            groupId = "booking-service",
            containerFactory = "paymentKafkaListenerContainerFactory"
    )
    public void consumePaymentSuccessful(
            PaymentSuccessfulEvent event
    ) {

        System.out.println(
                "PaymentSuccessfulEvent received: " + event
        );
        bookingService.confirmBooking(
                event.bookingId()
        );
    }
}