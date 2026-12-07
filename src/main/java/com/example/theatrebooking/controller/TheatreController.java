package com.example.theatrebooking.controller;

import com.example.theatrebooking.entity.TheatreBooking;
import com.example.theatrebooking.service.TheatreService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/theatre-bookings")
@CrossOrigin
public class TheatreController {
    private final TheatreService service;

    public TheatreController(TheatreService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TheatreBooking> create(@Valid @RequestBody TheatreBooking booking) {
        TheatreBooking saved = service.create(booking);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getBookingId()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @GetMapping
    public List<TheatreBooking> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public TheatreBooking findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public TheatreBooking update(@PathVariable Integer id, @Valid @RequestBody TheatreBooking booking) {
        return service.update(id, booking);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports/date")
    public List<TheatreBooking> byDate(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate showDate) {
        return service.byDate(showDate);
    }

    @GetMapping("/reports/movie")
    public List<TheatreBooking> byMovie(@RequestParam String movieName) {
        return service.byMovie(movieName);
    }

    @GetMapping("/reports/customer")
    public List<TheatreBooking> byCustomer(@RequestParam String customerName) {
        return service.byCustomer(customerName);
    }
}
