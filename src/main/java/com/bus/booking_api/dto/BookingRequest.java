package com.bus.booking_api.dto;

import lombok.Data;
import java.util.List;

@Data
public class BookingRequest {
    private Long tripId;
    private List<String> seatNumbers;
    private String passengerName;
    private String passengerPhone;
    private String passengerEmail;
    private String holdToken; // The token returned when seats were locked in Redis
}