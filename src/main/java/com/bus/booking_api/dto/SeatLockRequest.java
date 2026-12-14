package com.bus.booking_api.dto;

import lombok.Data;
import java.util.List;

@Data
public class SeatLockRequest {
    private List<String> seatNumbers; // e.g., ["A1", "A2"]
    private String holdToken;         // Optional existing token to refresh lock
}