
package com.example.Route.service;

import com.example.Route.NotificationType;
import com.example.Route.Role;
import com.example.Route.entity.Notification;
import com.example.Route.entity.User;
import com.example.Route.repository.NotificationRepository;
import com.example.Route.repository.UserRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            CurrentUserService currentUserService) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
    }

    // Create a notification for a user
    public Notification createNotification(
            Long userId,
            NotificationType type,
            String title,
            String message) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (type == null || title == null || title.isBlank()
                || message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Notification type, title and message are required");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        return notificationRepository.save(notification);
    }

    // Get all notifications of a user
    @Transactional(readOnly = true)
    public List<Notification> getNotificationsByUser(Long userId) {

        validateOwnership(userId);

        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
    }

    // Get unread notifications of a user
    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications(Long userId) {

        validateOwnership(userId);

        return notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
    }

    // Get unread notification count
    @Transactional(readOnly = true)
    public long getUnreadNotificationCount(Long userId) {

        validateOwnership(userId);

        return notificationRepository
                .countByUserIdAndIsReadFalse(userId);
    }

    // Mark one notification as read
    public Notification markAsRead(Long notificationId) {

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        validateOwnership(notification.getUser().getId());

        if (!Boolean.TRUE.equals(notification.getIsRead())) {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
        }

        return notificationRepository.save(notification);
    }

    // Mark all notifications as read
    public void markAllAsRead(Long userId) {

        validateOwnership(userId);

        List<Notification> notifications =
                notificationRepository
                        .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);

        LocalDateTime now = LocalDateTime.now();

        for (Notification notification : notifications) {
            notification.setIsRead(true);
            notification.setReadAt(now);
        }

        notificationRepository.saveAll(notifications);
    }

    // Delete one notification
    public void deleteNotification(Long notificationId) {

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        validateOwnership(notification.getUser().getId());

        notificationRepository.delete(notification);
    }

    // Delete all notifications of a user
    public void deleteAllNotifications(Long userId) {

        validateOwnership(userId);

        notificationRepository.deleteByUserId(userId);
    }

    // Validate access using the authenticated user
    private void validateOwnership(Long requestedUserId) {

        if (requestedUserId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        Long currentUserId = currentUserService.getCurrentUserId();
        String currentUserRole = currentUserService.getCurrentUserRole();

        if (Role.ADMIN.name().equals(currentUserRole)) {

            if (!userRepository.existsById(requestedUserId)) {
                throw new RuntimeException("User not found");
            }

            return;
        }

        if (!currentUserId.equals(requestedUserId)) {
            throw new AccessDeniedException(
                    "You are not authorized to access these notifications");
        }
    }


    // Notify passenger about the ride-start OTP
    public void sendRideStartOtp(
            Long passengerId,
            Long bookingId,
            String otp) {

        if (otp == null || !otp.matches("\\d{6}")) {
            throw new IllegalArgumentException("Invalid ride OTP");
        }

        createNotification(
                passengerId,
                NotificationType.BOOKING_CONFIRMED,
                "Ride Start OTP",
                "Your booking #" + bookingId
                        + " is confirmed. Your ride-start OTP is "
                        + otp
                        + ". Share this OTP with your driver to start the ride. "
                        + "Do not share it with anyone else."
        );
    }

}
