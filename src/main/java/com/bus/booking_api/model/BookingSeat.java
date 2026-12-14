package com.bus.booking_api.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "booking_seats", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"trip_id", "seat_label"})
})
@Data
public class BookingSeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trip_id")
    private Long tripId;

    @Column(name = "seat_label")
    private String seatLabel;

    @ManyToOne
    @JoinColumn(name = "booking_id")
    private Booking booking;
}