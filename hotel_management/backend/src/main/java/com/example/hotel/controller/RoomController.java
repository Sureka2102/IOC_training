package com.example.hotel.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.example.hotel.exception.BadRequestException;
import com.example.hotel.model.CleaningStatus;
import com.example.hotel.model.Room;
import com.example.hotel.model.BookingStatus;
import com.example.hotel.repository.BookingRepository;
import com.example.hotel.repository.RoomRepository;
import com.example.hotel.service.HotelService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomRepository rooms;
    private final BookingRepository bookings;
    private final HotelService hotel;

    public RoomController(RoomRepository rooms, BookingRepository bookings, HotelService hotel) {
        this.rooms = rooms;
        this.bookings = bookings;
        this.hotel = hotel;
    }

    @GetMapping
    List<Room> all() { return rooms.findAll(); }

    @GetMapping("/availability")
    List<Map<String, Object>> availability(@RequestParam LocalDate checkIn, @RequestParam LocalDate checkOut) {
        if (!checkOut.isAfter(checkIn)) throw new BadRequestException("Check-out must be after check-in.");
        return rooms.findAll().stream().map(room -> {
            boolean available = room.getCleaningStatus() == CleaningStatus.CLEAN
                    && !bookings.hasOverlappingBooking(room.getId(), checkIn, checkOut,
                            List.of(BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN));
            return Map.<String, Object>of("room", room, "available", available);
        }).toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    Room create(@Valid @RequestBody Room room) {
        room.setId(null);
        if (rooms.existsByNumber(room.getNumber())) throw new BadRequestException("Room number already exists.");
        return rooms.save(room);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    Room update(@PathVariable Long id, @Valid @RequestBody Room input) {
        Room room = hotel.findRoom(id);
        if (rooms.existsByNumberAndIdNot(input.getNumber(), id))
            throw new BadRequestException("Room number already exists.");
        room.setNumber(input.getNumber());
        room.setType(input.getType());
        room.setRate(input.getRate());
        room.setCapacity(input.getCapacity());
        return rooms.save(room);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    void delete(@PathVariable Long id) {
        Room room = hotel.findRoom(id);
        if (bookings.findAll().stream().anyMatch(booking -> booking.getRoom().getId().equals(id)))
            throw new BadRequestException("Rooms with booking history cannot be deleted.");
        rooms.delete(room);
    }

    @PutMapping("/{id}/cleaning")
    Room cleaning(@PathVariable Long id, @RequestBody Map<String, String> body) {
        CleaningStatus status;
        try {
            status = CleaningStatus.valueOf(body.getOrDefault("status", ""));
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Cleaning status must be CLEAN, NEEDS_CLEANING, or IN_PROGRESS.");
        }
        Room room = hotel.findRoom(id);
        room.setCleaningStatus(status);
        return rooms.save(room);
    }
}
