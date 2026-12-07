package com.example.theatrebooking;

import com.example.theatrebooking.entity.TheatreBooking;
import com.example.theatrebooking.repository.TheatreRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.time.LocalDate;

@SpringBootApplication
public class TheatreBookingApplication {
    public static void main(String[] args) {
        SpringApplication.run(TheatreBookingApplication.class, args);
    }

    // Adds demo rows on first launch only, so the dashboard is not blank.
    @Bean
    CommandLineRunner loadDemoBookings(TheatreRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                saveDemo(repository, "Ananya", "Avengers: Endgame", LocalDate.now().plusDays(1), "10:30", 2, "180.00");
                saveDemo(repository, "Rahul", "Interstellar", LocalDate.now().plusDays(2), "18:45", 3, "220.00");
                saveDemo(repository, "Priya", "Inception", LocalDate.now().plusDays(3), "14:00", 1, "200.00");
            }
        };
    }

    private void saveDemo(TheatreRepository repository, String customer, String movie,
                          LocalDate date, String time, int seats, String price) {
        TheatreBooking booking = new TheatreBooking();
        booking.setCustomerName(customer);
        booking.setMovieName(movie);
        booking.setShowDate(date);
        booking.setShowTime(time);
        booking.setSeatsBooked(seats);
        booking.setUnitPrice(new BigDecimal(price));
        booking.calculateTotal();
        repository.save(booking);
    }
}
