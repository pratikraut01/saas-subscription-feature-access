package com.saas.subscription.service;

import com.saas.subscription.model.Subscription;
import com.saas.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EntitlementService {

    private final SubscriptionRepository subscriptionRepository;

    @Value("${app.grace-period-days:7}")
    private long graceDays;

    public Map<String, Boolean> calculateEntitlements(Long orgId, Instant now) {
        Subscription sub = subscriptionRepository.findByOrganizationId(orgId)
                .orElseThrow(() -> new IllegalArgumentException("No subscription"));

        boolean hasAccess = switch (sub.getStatus()) {
            case ACTIVE -> true;
            case TRIAL -> sub.getTrialEnd() != null && now.isBefore(sub.getTrialEnd());
            case PAST_DUE -> {
                Instant graceEnd = sub.getCurrentPeriodEnd() != null
                        ? sub.getCurrentPeriodEnd().plus(graceDays, ChronoUnit.DAYS)
                        : now;
                yield now.isBefore(graceEnd);
            }
            case CANCELLED -> false;
        };

        return Map.of(
                "advanced_reports", hasAccess && "PRO".equals(sub.getPlanCode()),
                "api_access", hasAccess,
                "priority_support", hasAccess && "ENTERPRISE".equals(sub.getPlanCode())
        );
    }

    public boolean hasFeatureAccess(Long orgId, String featureKey, Instant now) {
        return calculateEntitlements(orgId, now).getOrDefault(featureKey, false);
    }
}
