package com.example.hotel.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.hotel.exception.BadRequestException;
import com.example.hotel.exception.NotFoundException;
import com.example.hotel.model.*;
import com.example.hotel.repository.*;

@Service
public class HotelService {
    private final RoomRepository rooms;
    private final GuestRepository guests;
    private final BookingRepository bookings;

    public HotelService(RoomRepository rooms, GuestRepository guests, BookingRepository bookings) {
        this.rooms = rooms;
        this.guests = guests;
        this.bookings = bookings;
    }

    @Transactional
    public Booking createBooking(Long guestId, Long roomId, LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new BadRequestException("Check-out must be after check-in.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new BadRequestException("Check-in date cannot be in the past.");
        }
        Guest guest = guests.findById(guestId).orElseThrow(() -> new NotFoundException("Guest not found."));
        Room room = rooms.findById(roomId).orElseThrow(() -> new NotFoundException("Room not found."));
        if (room.getCleaningStatus() != CleaningStatus.CLEAN) {
            throw new BadRequestException("This room is not ready for a booking.");
        }
        if (bookings.hasOverlappingBooking(roomId, checkIn, checkOut,
                List.of(BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN))) {
            throw new BadRequestException("This room is already booked for the selected dates.");
        }
        Booking booking = new Booking();
        booking.setGuest(guest);
        booking.setRoom(room);
        booking.setCheckInDate(checkIn);
        booking.setCheckOutDate(checkOut);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setRatePerNight(room.getRate());
        booking.setTotalAmount(booking.getRatePerNight() * ChronoUnit.DAYS.between(checkIn, checkOut));
        return bookings.save(booking);
    }

    @Transactional
    public Booking cancelBooking(Long id) {
        Booking booking = findBooking(id);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("Only confirmed bookings can be cancelled.");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        return booking;
    }

    @Transactional
    public Booking checkIn(Long id) {
        Booking booking = findBooking(id);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("Only confirmed bookings can be checked in.");
        }
        if (booking.getCheckInDate().isAfter(LocalDate.now())) {
            throw new BadRequestException("This guest's check-in date is in the future.");
        }
        booking.setStatus(BookingStatus.CHECKED_IN);
        return booking;
    }

    @Transactional
    public Booking checkOut(Long id) {
        Booking booking = findBooking(id);
        if (booking.getStatus() != BookingStatus.CHECKED_IN) {
            throw new BadRequestException("Only checked-in guests can be checked out.");
        }
        booking.setStatus(BookingStatus.CHECKED_OUT);
        booking.getRoom().setCleaningStatus(CleaningStatus.NEEDS_CLEANING);
        return booking;
    }

    public Booking findBooking(Long id) {
        return bookings.findById(id).orElseThrow(() -> new NotFoundException("Booking not found."));
    }

    public Room findRoom(Long id) {
        return rooms.findById(id).orElseThrow(() -> new NotFoundException("Room not found."));
    }

    public Guest findGuest(Long id) {
        return guests.findById(id).orElseThrow(() -> new NotFoundException("Guest not found."));
    }
}
