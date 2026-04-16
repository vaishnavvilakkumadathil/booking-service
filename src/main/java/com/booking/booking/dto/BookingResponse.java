package com.booking.booking.dto;

import com.booking.booking.model.ActivityDetails;
import com.booking.booking.model.Booking;
import com.booking.booking.model.FlightDetails;
import com.booking.booking.model.HotelDetails;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingResponse {

    private String bookingId;
    private String tripId;
    private String userId;
    private Booking.BookingType bookingType;
    private Booking.BookingStatus status;
    private Double totalCost;

    private HotelDetails hotelDetails;
    private FlightDetails flightDetails;
    private ActivityDetails activityDetails;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
