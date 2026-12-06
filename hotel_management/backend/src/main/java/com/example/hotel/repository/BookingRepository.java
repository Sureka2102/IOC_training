package com.example.hotel.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.hotel.model.Booking;
import com.example.hotel.model.BookingStatus;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("select count(b) > 0 from Booking b where b.room.id = :roomId "
            + "and b.status in :statuses and b.checkInDate < :checkOut and b.checkOutDate > :checkIn")
    boolean hasOverlappingBooking(@Param("roomId") Long roomId, @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut, @Param("statuses") List<BookingStatus> statuses);

    @Query("select b from Booking b where b.room.id = :roomId and b.status in :statuses "
            + "and b.checkInDate < :checkOut and b.checkOutDate > :checkIn")
    List<Booking> findOverlappingBookings(@Param("roomId") Long roomId, @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut, @Param("statuses") List<BookingStatus> statuses);

    List<Booking> findByStatus(BookingStatus status);
    long countByStatus(BookingStatus status);
    @Query("select coalesce(sum(b.totalAmount), 0) from Booking b where b.status <> :status")
    double sumRevenue(@Param("status") BookingStatus status);
}
