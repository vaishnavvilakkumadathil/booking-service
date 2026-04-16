package com.booking.booking.service;

import com.booking.booking.dto.BookingResponse;
import com.booking.booking.dto.CreateBookingRequest;
import com.booking.booking.dto.UpdateBookingRequest;
import com.booking.booking.grpc.client.NotificationServiceGrpcClient;
import com.booking.booking.grpc.client.TripServiceGrpcClient;
import com.booking.booking.model.Booking;
import com.booking.booking.repository.BookingRepository;
import com.booking.common.exception.ResourceNotFoundException;
import com.booking.common.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TripServiceGrpcClient tripServiceGrpcClient;
    private final NotificationServiceGrpcClient notificationServiceGrpcClient;

    public BookingResponse createBooking(CreateBookingRequest request) {
        log.info("Creating booking for trip: {} and user: {}", request.getTripId(), request.getUserId());

        // Validate trip exists and belongs to user via gRPC
        if (!tripServiceGrpcClient.validateTrip(request.getTripId(), request.getUserId())) {
            throw new ValidationException("Invalid trip ID or user does not own this trip");
        }

        // Validate booking details based on type
        validateBookingDetails(request);

        Booking booking = new Booking();
        booking.setBookingId(UUID.randomUUID().toString());
        booking.setTripId(request.getTripId());
        booking.setUserId(request.getUserId());
        booking.setBookingType(request.getBookingType());
        booking.setStatus(Booking.BookingStatus.PENDING);
        booking.setTotalCost(request.getTotalCost());

        // Set polymorphic details based on booking type
        switch (request.getBookingType()) {
            case HOTEL:
                booking.setHotelDetails(request.getHotelDetails());
                break;
            case FLIGHT:
                booking.setFlightDetails(request.getFlightDetails());
                break;
            case ACTIVITY:
                booking.setActivityDetails(request.getActivityDetails());
                break;
        }

        booking.setCreatedAt(LocalDateTime.now());
        booking.setUpdatedAt(LocalDateTime.now());

        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking created successfully: {}", savedBooking.getBookingId());

        // Trigger notification via gRPC
        try {
            String notificationMessage = String.format(
                    "Your %s booking has been created for trip %s",
                    request.getBookingType().name().toLowerCase(),
                    request.getTripId()
            );
            notificationServiceGrpcClient.createNotification(
                    request.getUserId(),
                    notificationMessage,
                    "BOOKING_CREATED",
                    savedBooking.getBookingId(),
                    request.getIpAddress()
            );
            log.info("Notification triggered for booking: {}", savedBooking.getBookingId());
        } catch (Exception e) {
            log.error("Failed to send notification: {}", e.getMessage());
            // Continue even if notification fails
        }

        return mapToResponse(savedBooking);
    }

    public BookingResponse getBookingById(String bookingId) {
        log.info("Fetching booking by ID: {}", bookingId);
        Booking booking = bookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));
        return mapToResponse(booking);
    }

    public List<BookingResponse> getBookingsByTripId(String tripId) {
        log.info("Fetching bookings for trip: {}", tripId);
        return bookingRepository.findByTripId(tripId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<BookingResponse> getBookingsByUserId(String userId) {
        log.info("Fetching bookings for user: {}", userId);
        return bookingRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public BookingResponse updateBooking(String bookingId, UpdateBookingRequest request) {
        log.info("Updating booking: {}", bookingId);

        Booking booking = bookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));

        if (request.getStatus() != null) {
            booking.setStatus(request.getStatus());
        }
        if (request.getTotalCost() != null) {
            booking.setTotalCost(request.getTotalCost());
        }

        // Update polymorphic details based on booking type
        switch (booking.getBookingType()) {
            case HOTEL:
                if (request.getHotelDetails() != null) {
                    booking.setHotelDetails(request.getHotelDetails());
                }
                break;
            case FLIGHT:
                if (request.getFlightDetails() != null) {
                    booking.setFlightDetails(request.getFlightDetails());
                }
                break;
            case ACTIVITY:
                if (request.getActivityDetails() != null) {
                    booking.setActivityDetails(request.getActivityDetails());
                }
                break;
        }

        booking.setUpdatedAt(LocalDateTime.now());

        Booking updatedBooking = bookingRepository.save(booking);
        log.info("Booking updated successfully: {}", bookingId);

        return mapToResponse(updatedBooking);
    }

    public void deleteBooking(String bookingId) {
        log.info("Deleting booking: {}", bookingId);
        Booking booking = bookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));
        bookingRepository.delete(booking);
        log.info("Booking deleted successfully: {}", bookingId);
    }

    private void validateBookingDetails(CreateBookingRequest request) {
        switch (request.getBookingType()) {
            case HOTEL:
                if (request.getHotelDetails() == null) {
                    throw new ValidationException("Hotel details are required for hotel bookings");
                }
                if (request.getHotelDetails().getCheckOutDate()
                        .isBefore(request.getHotelDetails().getCheckInDate())) {
                    throw new ValidationException("Check-out date must be after check-in date");
                }
                break;
            case FLIGHT:
                if (request.getFlightDetails() == null) {
                    throw new ValidationException("Flight details are required for flight bookings");
                }
                if (request.getFlightDetails().getArrivalTime()
                        .isBefore(request.getFlightDetails().getDepartureTime())) {
                    throw new ValidationException("Arrival time must be after departure time");
                }
                break;
            case ACTIVITY:
                if (request.getActivityDetails() == null) {
                    throw new ValidationException("Activity details are required for activity bookings");
                }
                break;
        }
    }

    private BookingResponse mapToResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setBookingId(booking.getBookingId());
        response.setTripId(booking.getTripId());
        response.setUserId(booking.getUserId());
        response.setBookingType(booking.getBookingType());
        response.setStatus(booking.getStatus());
        response.setTotalCost(booking.getTotalCost());
        response.setHotelDetails(booking.getHotelDetails());
        response.setFlightDetails(booking.getFlightDetails());
        response.setActivityDetails(booking.getActivityDetails());
        response.setCreatedAt(booking.getCreatedAt());
        response.setUpdatedAt(booking.getUpdatedAt());
        return response;
    }
}
