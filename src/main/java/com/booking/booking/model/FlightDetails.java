package com.booking.booking.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FlightDetails {
    private String airlineName;
    private String flightNumber;
    private String departureAirport;
    private String arrivalAirport;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private String seatNumber;
    private String classType;
    private String pnr;
}
