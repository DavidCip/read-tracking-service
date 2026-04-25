package com.example.readtrackingservice.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Entity
@Table(
    name = "message_reads",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_message_customer",
        columnNames = {"message_id", "customer_id"}
    ))

@Getter
@Setter
public class ReadMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "message_id")
    private Message message;

    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "read_at")
    private Instant readAt;
}