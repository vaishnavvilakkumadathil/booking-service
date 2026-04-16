package com.booking.booking.grpc;

import com.booking.booking.model.Booking;
import com.booking.booking.repository.BookingRepository;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;
import java.util.Optional;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class BookingGrpcServiceImpl extends BookingServiceGrpc.BookingServiceImplBase {

    private final BookingRepository bookingRepository;

    @Override
    public void getBookingById(GetBookingByIdRequest request, StreamObserver<GetBookingByIdResponse> responseObserver) {
        log.info("gRPC GetBookingById called for bookingId: {}", request.getBookingId());

        Optional<Booking> bookingOpt = bookingRepository.findByBookingId(request.getBookingId());

        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            GetBookingByIdResponse response = GetBookingByIdResponse.newBuilder()
                    .setBookingId(booking.getBookingId())
                    .setTripId(booking.getTripId())
                    .setUserId(booking.getUserId())
                    .setBookingType(booking.getBookingType().name())
                    .setStatus(booking.getStatus().name())
                    .setTotalCost(booking.getTotalCost())
                    .setCreatedAt(booking.getCreatedAt().toString())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            log.info("GetBookingById successful: {}", request.getBookingId());
        } else {
            log.error("Booking not found: {}", request.getBookingId());
            responseObserver.onError(new RuntimeException("Booking not found: " + request.getBookingId()));
        }
    }

    @Override
    public void getBookingsByTripId(GetBookingsByTripIdRequest request,
                                    StreamObserver<GetBookingsByTripIdResponse> responseObserver) {
        log.info("gRPC GetBookingsByTripId called for tripId: {}", request.getTripId());

        List<Booking> bookings = bookingRepository.findByTripId(request.getTripId());

        GetBookingsByTripIdResponse.Builder responseBuilder = GetBookingsByTripIdResponse.newBuilder();

        for (Booking booking : bookings) {
            GetBookingByIdResponse bookingResponse = GetBookingByIdResponse.newBuilder()
                    .setBookingId(booking.getBookingId())
                    .setTripId(booking.getTripId())
                    .setUserId(booking.getUserId())
                    .setBookingType(booking.getBookingType().name())
                    .setStatus(booking.getStatus().name())
                    .setTotalCost(booking.getTotalCost())
                    .setCreatedAt(booking.getCreatedAt().toString())
                    .build();
            responseBuilder.addBookings(bookingResponse);
        }

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
        log.info("GetBookingsByTripId successful: {} bookings found", bookings.size());
    }
}
