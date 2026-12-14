package com.bus.booking_api.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "stations")
@Data
public class Station {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String city; // e.g., "Phnom Penh", "Siem Reap"

    private String address;
    private Double latitude;
    private Double longitude;
}