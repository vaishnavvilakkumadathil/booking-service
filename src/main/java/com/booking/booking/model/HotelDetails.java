package com.booking.booking.model;

import lombok.Data;

import java.time.LocalDate;

@Data
public class HotelDetails {
    private String hotelName;
    private String address;
    private String roomType;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer numberOfGuests;
    private String confirmationNumber;
}
