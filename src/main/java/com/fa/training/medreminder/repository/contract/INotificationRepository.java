package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.Notification;
import com.fa.training.medreminder.entity.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface INotificationRepository extends JpaRepository<Notification, Long> {

    // Fetch notifications for the inbox, newest first
    @Query("""
    SELECT n FROM Notification n
    WHERE n.account.username = :username
    AND (:type IS NULL OR n.type = :type)
    ORDER BY n.sentAt DESC
""")
    Page<Notification> findNotifications(
            @Param("username") String username,
            @Param("type") NotificationType type,
            Pageable pageable
    );
    // Count unread messages
    long countByAccountUsernameAndIsReadFalse(String username);

    // Helper to mark all as read
    List<Notification> findByAccountUsernameAndIsReadFalse(String username);


}
