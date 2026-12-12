
package com.example.Route.repository;

import com.example.Route.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Find all notifications belonging to a user
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Find unread notifications belonging to a user
    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(
            Long userId
    );

    // Find read notifications belonging to a user
    List<Notification> findByUserIdAndIsReadTrue(Long userId);

    // Count unread notifications
    long countByUserIdAndIsReadFalse(Long userId);

    // Check whether a notification belongs to a particular user
    boolean existsByIdAndUserId(Long notificationId, Long userId);

    // Delete all notifications belonging to a user
    void deleteByUserId(Long userId);
}
