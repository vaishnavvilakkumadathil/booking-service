package com.booking.booking.dto;

import com.booking.booking.model.ActivityDetails;
import com.booking.booking.model.Booking;
import com.booking.booking.model.FlightDetails;
import com.booking.booking.model.HotelDetails;
import lombok.Data;

@Data
public class UpdateBookingRequest {

    private Booking.BookingStatus status;
    private Double totalCost;

    private HotelDetails hotelDetails;
    private FlightDetails flightDetails;
    private ActivityDetails activityDetails;
}
