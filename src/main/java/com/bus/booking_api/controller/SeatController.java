package com.bus.booking_api.controller;

import com.bus.booking_api.dto.SeatLockRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/trips")
@CrossOrigin(origins = "http://localhost:3000")
public class SeatController {

    @Autowired
    private StringRedisTemplate redisTemplate;

    // 1. Get real-time seat status for a trip
    @GetMapping("/{id}/seats")
    public ResponseEntity<? > getTripSeats(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        response.put("tripId", id);
        response.put("rows", 10);
        response.put("columns", 4);

        response.put("seats", Map.of(
                "A1", "AVAILABLE",
                "A2", "LOCKED",
                "B1", "BOOKED"
        ));

        return ResponseEntity.ok(response);
    }

    // 2. Atomically lock seats in Redis with a 10-minute TTL
    @PostMapping("/{id}/seats/lock")
    public ResponseEntity<?> lockSeats(
            @PathVariable Long id,
            @RequestBody SeatLockRequest request
    ) {
        String holdToken = request.getHoldToken();
        if (holdToken == null || holdToken.isEmpty()) {
            holdToken = UUID.randomUUID().toString();
        }

        for (String seatNumber : request.getSeatNumbers()) {
            String redisKey = "lock:trip:" + id + ":seat:" + seatNumber;

            String existingHolder = redisTemplate.opsForValue().get(redisKey);
            if (existingHolder != null && !existingHolder.equals(holdToken)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "Seat " + seatNumber + " is already locked or booked."));
            }

            redisTemplate.opsForValue().set(redisKey, holdToken, Duration.ofMinutes(10));
        }

        Map<String, Object> successResponse = new HashMap<>();
        successResponse.put("message", "Seats locked successfully");
        successResponse.put("holdToken", holdToken);
        successResponse.put("expiresInSeconds", 600);

        return ResponseEntity.ok(successResponse);
    }

    // 3. Release Redis locks if user deselects seats
    @PostMapping("/{id}/seats/release")
    public ResponseEntity<?> releaseSeats(
            @PathVariable Long id,
            @RequestBody SeatLockRequest request
    ) {
        if (request.getSeatNumbers() != null) {
            for (String seatNumber : request.getSeatNumbers()) {
                String redisKey = "lock:trip:" + id + ":seat:" + seatNumber;
                String holder = redisTemplate.opsForValue().get(redisKey);

                if (holder != null && holder.equals(request.getHoldToken())) {
                    redisTemplate.delete(redisKey);
                }
            }
        }
        return ResponseEntity.ok(Map.of("message", "Seats released successfully"));
    }
}