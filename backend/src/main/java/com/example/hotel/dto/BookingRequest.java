package com.example.hotel.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BookingRequest(@NotNull @Positive Long guestId, @NotNull @Positive Long roomId,
        @NotNull LocalDate checkInDate, @NotNull LocalDate checkOutDate) { }
