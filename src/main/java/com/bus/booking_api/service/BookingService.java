package com.bus.booking_api.service;

import com.bus.booking_api.model.Booking;
import com.bus.booking_api.model.BookingSeat;
import com.bus.booking_api.model.BookingStatus;
import com.bus.booking_api.repository.BookingRepository;
import com.bus.booking_api.repository.BookingSeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private BookingSeatRepository bookingSeatRepository;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Transactional
    public Booking createBooking(Long tripId, List<String> seats, String holdToken,
                                 String name, String phone, String email) {

        // 1. Validate the Redis hold token for each seat
        for (String seat : seats) {
            String key = "seatlock:" + tripId + ":" + seat;
            String tokenInRedis = redisTemplate.opsForValue().get(key);

            if (tokenInRedis == null || !tokenInRedis.equals(holdToken)) {
                throw new IllegalStateException("Hold token is invalid or expired for seat: " + seat);
            }
        }

        // 2. Generate unique PNR
        String pnr = "PNR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        // 3. Save Booking record
        Booking booking = new Booking();
        booking.setPnr(pnr);
        booking.setTripId(tripId);
        booking.setPassengerName(name);
        booking.setPassengerPhone(phone);
        booking.setPassengerEmail(email);
        booking.setStatus(BookingStatus.PENDING);
        booking.setExpiresAt(LocalDateTime.now().plusMinutes(10));

        Booking savedBooking = bookingRepository.save(booking);

        // 4. Save Booking Seats (Triggers PostgreSQL UNIQUE constraint if duplicate)
        for (String seat : seats) {
            BookingSeat bookingSeat = new BookingSeat();
            bookingSeat.setTripId(tripId);
            bookingSeat.setSeatLabel(seat);
            bookingSeat.setBooking(savedBooking);

            bookingSeatRepository.save(bookingSeat);
        }

        return savedBooking;
    }
}