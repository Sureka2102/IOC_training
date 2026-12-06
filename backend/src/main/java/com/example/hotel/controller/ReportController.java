package com.example.hotel.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.hotel.model.BookingStatus;
import com.example.hotel.repository.BookingRepository;
import com.example.hotel.repository.GuestRepository;
import com.example.hotel.repository.RoomRepository;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final GuestRepository guests;

    public ReportController(BookingRepository bookings, RoomRepository rooms, GuestRepository guests) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.guests = guests;
    }

    @GetMapping("/summary")
    Map<String, Object> summary() {
        return Map.of("roomCount", rooms.count(), "guestCount", guests.count(),
                "bookingCount", bookings.count(), "activeBookings",
                bookings.countByStatus(BookingStatus.CONFIRMED) + bookings.countByStatus(BookingStatus.CHECKED_IN),
                "revenue", bookings.sumRevenue(BookingStatus.CANCELLED));
    }
}
