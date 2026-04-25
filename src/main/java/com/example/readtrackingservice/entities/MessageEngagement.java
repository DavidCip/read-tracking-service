package com.example.readtrackingservice.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Entity
@Table(
    name = "message_engagements",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_message_engagement",
        columnNames = {"message_id", "customer_id"}
    )
)
@Getter
@Setter
public class MessageEngagement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "message_id")
    private Message message;

    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "engaged_at")
    private Instant engagedAt;
}