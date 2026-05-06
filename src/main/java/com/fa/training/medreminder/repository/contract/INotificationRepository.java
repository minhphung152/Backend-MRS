package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface INotificationRepository extends JpaRepository<Notification, Long> {

    // Fetch notifications for the inbox, newest first
    @EntityGraph(attributePaths = {"medicationSchedule"})
    Page<Notification> findByAccountIdOrderBySentAtDesc(Long accountId, Pageable pageable);

    // Count unread messages
    long countByAccountIdAndIsReadFalse(Long accountId);

    // Helper to mark all as read
    List<Notification> findByAccountIdAndIsReadFalse(Long accountId);
}
