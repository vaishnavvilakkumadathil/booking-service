package com.booking.booking.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Document(collection = "bookings")
public class Booking {

    @Id
    private String id;

    @Indexed(unique = true)
    private String bookingId;

    @Indexed
    private String tripId;

    @Indexed
    private String userId;

    private BookingType bookingType;
    private BookingStatus status;
    private Double totalCost;

    // Polymorphic booking details
    private HotelDetails hotelDetails;
    private FlightDetails flightDetails;
    private ActivityDetails activityDetails;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum BookingType {
        HOTEL, FLIGHT, ACTIVITY
    }

    public enum BookingStatus {
        PENDING, CONFIRMED, CANCELLED, COMPLETED
    }
}
