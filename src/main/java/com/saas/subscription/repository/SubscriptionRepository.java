package com.saas.subscription.repository;

import com.saas.subscription.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findByOrganizationId(Long orgId);
    Optional<Subscription> findByProviderSubscriptionId(String providerId);
}
