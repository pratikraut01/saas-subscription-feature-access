package com.saas.subscription.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "webhook_inbox")
@Data
@NoArgsConstructor
public class WebhookInbox {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String eventId;
    private String payload;
    private String signature;
    private boolean processed;
    private Instant receivedAt = Instant.now();
}
