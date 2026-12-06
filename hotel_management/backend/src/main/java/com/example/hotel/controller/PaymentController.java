package com.example.hotel.controller;

import java.util.Map;
import java.time.temporal.ChronoUnit;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.hotel.model.Booking;
import com.example.hotel.service.HotelService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final HotelService hotel;

    public PaymentController(HotelService hotel) {
        this.hotel = hotel;
    }

    @GetMapping("/{bookingId}/bill")
    Map<String, Object> bill(@PathVariable Long bookingId) {
        Booking booking = hotel.findBooking(bookingId);
        long nights = ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate());
        return Map.of("bookingId", booking.getId(), "guestName", booking.getGuest().getName(),
                "roomNumber", booking.getRoom().getNumber(), "nights", nights,
                "ratePerNight", booking.getRatePerNight(), "totalAmount", booking.getTotalAmount());
    }
}
