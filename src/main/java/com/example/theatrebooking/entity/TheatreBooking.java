package com.example.theatrebooking.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "TheatreBookings")
public class TheatreBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BookingID")
    private Integer bookingId;

    @NotBlank(message = "Customer name is required")
    @Size(max = 100)
    @Column(name = "CustomerName", nullable = false, length = 100)
    private String customerName;

    @NotBlank(message = "Movie name is required")
    @Size(max = 100)
    @Column(name = "MovieName", nullable = false, length = 100)
    private String movieName;

    @NotNull(message = "Show date is required")
    @Column(name = "ShowDate", nullable = false)
    private LocalDate showDate;

    @NotBlank(message = "Show time is required")
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Show time must be in HH:mm format (24-hour)")
    @Column(name = "ShowTime", nullable = false, length = 20)
    private String showTime;

    @NotNull(message = "Seats booked is required")
    @Min(value = 1, message = "At least one seat must be booked")
    @Column(name = "SeatsBooked", nullable = false)
    private Integer seatsBooked;

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.01", message = "Unit price must be greater than zero")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "UnitPrice", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    // Calculated by the backend; clients must not be required to send this field.
    @Column(name = "TotalAmount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @PrePersist
    @PreUpdate
    public void calculateTotal() {
        if (unitPrice != null && seatsBooked != null) {
            totalAmount = unitPrice.multiply(BigDecimal.valueOf(seatsBooked));
        }
    }

    public Integer getBookingId() { return bookingId; }
    public void setBookingId(Integer bookingId) { this.bookingId = bookingId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getMovieName() { return movieName; }
    public void setMovieName(String movieName) { this.movieName = movieName; }
    public LocalDate getShowDate() { return showDate; }
    public void setShowDate(LocalDate showDate) { this.showDate = showDate; }
    public String getShowTime() { return showTime; }
    public void setShowTime(String showTime) { this.showTime = showTime; }
    public Integer getSeatsBooked() { return seatsBooked; }
    public void setSeatsBooked(Integer seatsBooked) { this.seatsBooked = seatsBooked; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
}
