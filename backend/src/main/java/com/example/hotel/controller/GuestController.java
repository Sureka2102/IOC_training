package com.example.hotel.controller;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.example.hotel.exception.BadRequestException;
import com.example.hotel.model.Guest;
import com.example.hotel.repository.BookingRepository;
import com.example.hotel.repository.GuestRepository;
import com.example.hotel.service.HotelService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/guests")
public class GuestController {
    private final GuestRepository guests;
    private final BookingRepository bookings;
    private final HotelService hotel;

    public GuestController(GuestRepository guests, BookingRepository bookings, HotelService hotel) {
        this.guests = guests;
        this.bookings = bookings;
        this.hotel = hotel;
    }

    @GetMapping
    List<Guest> all() { return guests.findAll(); }

    @PostMapping
    Guest create(@Valid @RequestBody Guest guest) {
        guest.setId(null);
        if (guests.existsByEmail(guest.getEmail())) throw new BadRequestException("Guest email already exists.");
        return guests.save(guest);
    }

    @PutMapping("/{id}")
    Guest update(@PathVariable Long id, @Valid @RequestBody Guest input) {
        Guest guest = hotel.findGuest(id);
        if (guests.existsByEmailAndIdNot(input.getEmail(), id))
            throw new BadRequestException("Guest email already exists.");
        guest.setName(input.getName());
        guest.setEmail(input.getEmail());
        guest.setPhone(input.getPhone());
        return guests.save(guest);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    void delete(@PathVariable Long id) {
        Guest guest = hotel.findGuest(id);
        if (bookings.findAll().stream().anyMatch(booking -> booking.getGuest().getId().equals(id)))
            throw new BadRequestException("Guests with booking history cannot be deleted.");
        guests.delete(guest);
    }
}
