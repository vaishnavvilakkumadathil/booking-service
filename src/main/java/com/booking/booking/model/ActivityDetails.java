package com.booking.booking.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityDetails {
    private String activityName;
    private String location;
    private String description;
    private LocalDateTime activityDateTime;
    private Integer duration; // in minutes
    private Integer numberOfPeople;
    private String confirmationCode;
}
