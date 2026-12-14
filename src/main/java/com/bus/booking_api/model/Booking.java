package com.bus.booking_api.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String pnr;

    private Long tripId;
    private String passengerName;
    private String passengerPhone;
    private String passengerEmail;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    private LocalDateTime expiresAt;
}
