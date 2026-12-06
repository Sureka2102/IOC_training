package com.example.hotel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.hotel.model.Guest;

public interface GuestRepository extends JpaRepository<Guest, Long> {
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
}
