package com.example.hotel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "rooms")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String number;

    @NotBlank
    @Column(nullable = false)
    private String type;

    @Positive
    @Column(nullable = false)
    private double rate;

    @Min(1)
    @Column(nullable = false)
    private int capacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CleaningStatus cleaningStatus = CleaningStatus.CLEAN;

    public Room() { }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getRate() { return rate; }
    public void setRate(double rate) { this.rate = rate; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public CleaningStatus getCleaningStatus() { return cleaningStatus; }
    public void setCleaningStatus(CleaningStatus cleaningStatus) { this.cleaningStatus = cleaningStatus; }
}
