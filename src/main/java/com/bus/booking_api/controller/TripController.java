package com.bus.booking_api.controller;

import com.bus.booking_api.model.Trip;
import com.bus.booking_api.repository.TripRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/trips")
@CrossOrigin(origins = "http://localhost:3000")
public class TripController {

    @Autowired
    private TripRepository tripRepository;

    // Get all trips
    @GetMapping("")
    public ResponseEntity<List<Trip>> getAllTrips() {
        List<Trip> trips = tripRepository.findAll();
        return ResponseEntity.ok(trips);
    }

    // Search trips with filters and sorting
    @GetMapping("/search")
    public ResponseEntity<List<Trip>> searchTrips(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime departAfter,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime departBefore,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String busType,
            @RequestParam(required = false, defaultValue = "departure") String sort
    ) {
        Specification<Trip> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (from != null && !from.isEmpty()) {
                predicates.add(cb.equal(cb.lower(root.get("origin").get("city")), from.toLowerCase()));
            }
            if (to != null && !to.isEmpty()) {
                predicates.add(cb.equal(cb.lower(root.get("destination").get("city")), to.toLowerCase()));
            }
            if (date != null) {
                predicates.add(cb.between(
                        root.get("departureTime"),
                        date.atStartOfDay(),
                        date.atTime(LocalTime.MAX)
                ));
            }
            if (departAfter != null) {
                predicates.add(cb.greaterThanOrEqualTo(cb.function("time", LocalTime.class, root.get("departureTime")), departAfter));
            }
            if (departBefore != null) {
                predicates.add(cb.lessThanOrEqualTo(cb.function("time", LocalTime.class, root.get("departureTime")), departBefore));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (busType != null && !busType.isEmpty()) {
                predicates.add(cb.equal(cb.upper(root.get("busType")), busType.toUpperCase()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // Determine sorting
        org.springframework.data.domain.Sort sorting = org.springframework.data.domain.Sort.by("departureTime").ascending();
        if ("price".equalsIgnoreCase(sort)) {
            sorting = org.springframework.data.domain.Sort.by("price").ascending();
        } else if ("duration".equalsIgnoreCase(sort)) {
            sorting = org.springframework.data.domain.Sort.by("durationMinutes").ascending();
        }

        List<Trip> trips = tripRepository.findAll(spec, sorting);
        return ResponseEntity.ok(trips);
    }

    // Get a single trip by ID
    @GetMapping("/{id}")
    public ResponseEntity<Trip> getTripById(@PathVariable Long id) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + id));
        return ResponseEntity.ok(trip);
    }
}