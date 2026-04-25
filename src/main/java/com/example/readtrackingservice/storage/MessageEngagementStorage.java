package com.example.readtrackingservice.storage;

import com.example.readtrackingservice.entities.MessageEngagement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageEngagementStorage extends JpaRepository<MessageEngagement, Long> {

    boolean existsByMessage_IdAndCustomer_Id(Long messageId, Long customerId);

    long countByMessage_Id(Long messageId);
}