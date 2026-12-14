package com.bus.booking_api.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "trips")
@Data
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String operator; // e.g., "Giant Ibis", "Virak Buntham"

    @Column(nullable = false)
    private String busType; // e.g., "STANDARD", "VIP", "SLEEPER"

    private String plateNumber;

    @ManyToOne
    @JoinColumn(name = "origin_station_id", nullable = false)
    private Station origin;

    @ManyToOne
    @JoinColumn(name = "destination_station_id", nullable = false)
    private Station destination;

    @Column(nullable = false)
    private LocalDateTime departureTime;

    @Column(nullable = false)
    private LocalDateTime arrivalTime;

    private Integer durationMinutes;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    private String currency = "USD";

    private Integer totalSeats;
    private Integer availableSeats;
}