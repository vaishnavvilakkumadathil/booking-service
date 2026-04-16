package com.booking.booking.grpc.client;

import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TripServiceGrpcClient {

    @GrpcClient("trip-service")
    private TripServiceGrpc.TripServiceBlockingStub tripServiceStub;

    public boolean validateTrip(String tripId, String userId) {
        try {
            log.info("Validating trip via gRPC: tripId={}, userId={}", tripId, userId);
            ValidateTripRequest request = ValidateTripRequest.newBuilder()
                    .setTripId(tripId)
                    .setUserId(userId)
                    .build();

            ValidateTripResponse response = tripServiceStub.validateTrip(request);
            log.info("Trip validation result: {}", response.getValid());
            return response.getValid();
        } catch (Exception e) {
            log.error("Error validating trip via gRPC: {}", e.getMessage());
            return false;
        }
    }
}
