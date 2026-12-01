package com.saas.subscription.controller;

import com.saas.subscription.service.BillingWebhookService;
import com.saas.subscription.service.EntitlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AccessController {

    private final EntitlementService entitlementService;
    private final BillingWebhookService webhookService;

    @GetMapping("/organizations/{id}/subscription")
    public Map<String, Object> getSubscription(@PathVariable Long id) {
        return Map.of("organizationId", id, "status", "ACTIVE", "note", "See DB for full record");
    }

    @GetMapping("/organizations/{id}/entitlements")
    public Map<String, Boolean> entitlements(@PathVariable Long id) {
        return entitlementService.calculateEntitlements(id, Instant.now());
    }

    @GetMapping("/organizations/{id}/features/{key}/access")
    public Map<String, Object> featureAccess(@PathVariable Long id, @PathVariable String key) {
        boolean allowed = entitlementService.hasFeatureAccess(id, key, Instant.now());
        return Map.of("feature", key, "allowed", allowed, "checkedAt", Instant.now());
    }

    @PostMapping("/webhooks/billing")
    public ResponseEntity<?> billingWebhook(@RequestBody String payload,
                                            @RequestHeader("X-Signature") String signature) {
        webhookService.process(payload, signature);
        return ResponseEntity.ok(Map.of("status", "accepted"));
    }

    @PostMapping("/admin/reconcile")
    public Map<String, String> reconcile() {
        return Map.of("message", "Reconciliation started (operator only in production)");
    }
}
