package com.booking.booking.grpc.client;

import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationServiceGrpcClient {

    @GrpcClient("notification-service")
    private NotificationServiceGrpc.NotificationServiceBlockingStub notificationServiceStub;

    public String createNotification(String userId, String message, String notificationType,
                                     String relatedEntityId, String ipAddress) {
        try {
            log.info("Creating notification via gRPC for userId: {}", userId);
            CreateNotificationRequest request = CreateNotificationRequest.newBuilder()
                    .setUserId(userId)
                    .setMessage(message)
                    .setNotificationType(notificationType)
                    .setRelatedEntityId(relatedEntityId != null ? relatedEntityId : "")
                    .setIpAddress(ipAddress != null ? ipAddress : "")
                    .build();

            CreateNotificationResponse response = notificationServiceStub.createNotification(request);
            log.info("Notification created: {}, sent: {}, country: {}",
                    response.getNotificationId(), response.getSent(), response.getCountry());
            return response.getNotificationId();
        } catch (Exception e) {
            log.error("Error creating notification via gRPC: {}", e.getMessage());
            throw new RuntimeException("Failed to create notification", e);
        }
    }
}
