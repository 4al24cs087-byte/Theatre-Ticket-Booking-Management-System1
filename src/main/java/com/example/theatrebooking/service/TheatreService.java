package com.example.theatrebooking.service;

import com.example.theatrebooking.entity.TheatreBooking;
import com.example.theatrebooking.repository.TheatreRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class TheatreService {
    private final TheatreRepository repository;

    public TheatreService(TheatreRepository repository) {
        this.repository = repository;
    }

    public TheatreBooking create(TheatreBooking booking) {
        booking.setBookingId(null);
        booking.calculateTotal();
        return repository.save(booking);
    }

    public List<TheatreBooking> findAll() {
        return repository.findAll();
    }

    public TheatreBooking findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found: " + id));
    }

    public TheatreBooking update(Integer id, TheatreBooking input) {
        TheatreBooking existing = findById(id);
        existing.setCustomerName(input.getCustomerName());
        existing.setMovieName(input.getMovieName());
        existing.setShowDate(input.getShowDate());
        existing.setShowTime(input.getShowTime());
        existing.setSeatsBooked(input.getSeatsBooked());
        existing.setUnitPrice(input.getUnitPrice());
        existing.calculateTotal();
        return repository.save(existing);
    }

    public void delete(Integer id) {
        TheatreBooking existing = findById(id);
        repository.delete(existing);
    }

    public List<TheatreBooking> byDate(LocalDate date) {
        return repository.findByShowDate(date);
    }

    public List<TheatreBooking> byMovie(String movieName) {
        return repository.findByMovieNameIgnoreCase(movieName);
    }

    public List<TheatreBooking> byCustomer(String customerName) {
        return repository.findByCustomerNameIgnoreCase(customerName);
    }
}
