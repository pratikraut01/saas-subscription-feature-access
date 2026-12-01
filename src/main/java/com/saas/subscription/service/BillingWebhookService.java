package com.saas.subscription.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.saas.subscription.model.Subscription;
import com.saas.subscription.model.WebhookInbox;
import com.saas.subscription.repository.SubscriptionRepository;
import com.saas.subscription.repository.WebhookInboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BillingWebhookService {

    private final WebhookInboxRepository inboxRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${app.webhook-secret}")
    private String secret;

    public boolean verify(String payload, String signature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String computed = Base64.getEncoder().encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
            return computed.equals(signature);
        } catch (Exception e) {
            return false;
        }
    }

    @Transactional
    public void process(String rawPayload, String signature) {
        if (!verify(rawPayload, signature)) {
            throw new SecurityException("Invalid signature");
        }
        try {
            Map<?, ?> event = mapper.readValue(rawPayload, Map.class);
            String eventId = (String) event.get("eventId");
            if (inboxRepository.findByEventId(eventId).isPresent()) {
                return; // duplicate
            }
            WebhookInbox inbox = new WebhookInbox();
            inbox.setEventId(eventId);
            inbox.setPayload(rawPayload);
            inbox.setSignature(signature);
            inboxRepository.save(inbox);

            String providerSubId = (String) event.get("subscriptionId");
            Long version = ((Number) event.get("version")).longValue();
            subscriptionRepository.findByProviderSubscriptionId(providerSubId).ifPresent(sub -> {
                if (version > sub.getVersion()) {
                    sub.setStatus(Subscription.Status.valueOf((String) event.get("status")));
                    sub.setVersion(version);
                    sub.setUpdatedAt(Instant.now());
                    subscriptionRepository.save(sub);
                }
            });
            inbox.setProcessed(true);
            inboxRepository.save(inbox);
        } catch (Exception e) {
            throw new RuntimeException("Failed to process webhook", e);
        }
    }
}
