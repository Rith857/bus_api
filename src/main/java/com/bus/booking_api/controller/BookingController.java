package com.bus.booking_api.controller;

import com.bus.booking_api.model.Booking;
import com.bus.booking_api.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody Map<String, Object> request) {
        try {
            Long tripId = Long.valueOf(request.get("tripId").toString());
            List<String> seats = (List<String>) request.get("seats");
            String holdToken = (String) request.get("holdToken");
            String name = (String) request.get("passengerName");
            String phone = (String) request.get("passengerPhone");
            String email = (String) request.get("passengerEmail");

            Booking booking = bookingService.createBooking(tripId, seats, holdToken, name, phone, email);

            return ResponseEntity.ok(Map.of(
                    "pnr", booking.getPnr(),
                    "status", booking.getStatus(),
                    "expiresAt", booking.getExpiresAt().toString()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }
}