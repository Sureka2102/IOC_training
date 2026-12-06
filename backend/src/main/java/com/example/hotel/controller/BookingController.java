package com.example.hotel.controller;

import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.hotel.dto.BookingRequest;
import com.example.hotel.model.Booking;
import com.example.hotel.repository.BookingRepository;
import com.example.hotel.service.HotelService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingRepository bookings;
    private final HotelService hotel;

    public BookingController(BookingRepository bookings, HotelService hotel) {
        this.bookings = bookings;
        this.hotel = hotel;
    }

    @GetMapping
    List<Booking> all() { return bookings.findAll(); }

    @PostMapping
    Booking create(@Valid @RequestBody BookingRequest request) {
        return hotel.createBooking(request.guestId(), request.roomId(), request.checkInDate(), request.checkOutDate());
    }

    @PutMapping("/{id}/cancel")
    Booking cancel(@PathVariable Long id) { return hotel.cancelBooking(id); }

    @PutMapping("/{id}/check-in")
    Booking checkIn(@PathVariable Long id) { return hotel.checkIn(id); }

    @PutMapping("/{id}/check-out")
    Booking checkOut(@PathVariable Long id) { return hotel.checkOut(id); }

    @GetMapping("/upcoming")
    List<Booking> upcoming() {
        LocalDate today = LocalDate.now();
        return bookings.findByStatus(com.example.hotel.model.BookingStatus.CONFIRMED).stream()
                .filter(booking -> !booking.getCheckInDate().isBefore(today)).toList();
    }
}
