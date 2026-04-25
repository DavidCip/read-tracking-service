package com.example.readtrackingservice.storage;

import com.example.readtrackingservice.entities.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MessageStorage extends JpaRepository<Message, Long> {

    List<Message> findByActiveTrueOrderByIdDesc();
}