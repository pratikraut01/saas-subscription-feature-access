package com.saas.subscription.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "subscription")
@Data
@NoArgsConstructor
public class Subscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Organization organization;

    private String providerSubscriptionId;
    private String planCode; // PRO, ENTERPRISE, TRIAL

    @Enumerated(EnumType.STRING)
    private Status status = Status.TRIAL;

    private Instant trialEnd;
    private Instant currentPeriodEnd;
    private Instant cancelledAt;
    private Long version = 0L; // monotonic from provider

    private Instant updatedAt = Instant.now();

    public enum Status { TRIAL, ACTIVE, PAST_DUE, CANCELLED }
}
