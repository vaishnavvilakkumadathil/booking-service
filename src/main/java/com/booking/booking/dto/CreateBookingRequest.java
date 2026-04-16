package com.booking.booking.dto;

import com.booking.booking.model.ActivityDetails;
import com.booking.booking.model.Booking;
import com.booking.booking.model.FlightDetails;
import com.booking.booking.model.HotelDetails;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CreateBookingRequest {

    @NotBlank(message = "Trip ID is required")
    private String tripId;

    @NotBlank(message = "User ID is required")
    private String userId;

    @NotNull(message = "Booking type is required")
    private Booking.BookingType bookingType;

    @NotNull(message = "Total cost is required")
    @Positive(message = "Total cost must be positive")
    private Double totalCost;

    private HotelDetails hotelDetails;
    private FlightDetails flightDetails;
    private ActivityDetails activityDetails;

    private String ipAddress;
}
