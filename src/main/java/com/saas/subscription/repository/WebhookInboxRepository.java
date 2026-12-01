package com.saas.subscription.repository;

import com.saas.subscription.model.WebhookInbox;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface WebhookInboxRepository extends JpaRepository<WebhookInbox, Long> {
    Optional<WebhookInbox> findByEventId(String eventId);
}
