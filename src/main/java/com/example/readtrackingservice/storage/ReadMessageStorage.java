package com.example.readtrackingservice.storage;

import com.example.readtrackingservice.entities.ReadMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReadMessageStorage extends JpaRepository<ReadMessage, Long> {

    boolean existsByMessage_IdAndCustomer_Id(Long messageId, Long customerId);

    long countByMessage_Id(Long messageId);
}