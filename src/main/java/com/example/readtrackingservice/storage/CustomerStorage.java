package com.example.readtrackingservice.storage;

import com.example.readtrackingservice.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerStorage extends JpaRepository<Customer, Long> {
}