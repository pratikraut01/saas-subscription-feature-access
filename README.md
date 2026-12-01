# SaaS Subscription and Feature Access Service

Translates trusted billing state into an explicit product access policy.

## Policy Decision Table (before coding)

| Subscription State | Trial Active? | Past Grace? | Features Allowed                  | Notes |
|--------------------|---------------|-------------|-----------------------------------|-------|
| TRIAL              | Yes           | No          | All plan features                 | Until trial_end |
| TRIAL              | No (expired)  | -           | None                              | Convert or cancel |
| ACTIVE             | -             | -           | All plan features                 | Paid and current |
| PAST_DUE           | -             | No          | All plan features (grace)         | Grace period active |
| PAST_DUE           | -             | Yes         | None                              | Grace expired |
| CANCELLED          | -             | -           | None                              | Effective immediately or at period end |

**Examples:**
- Org A on Pro plan, ACTIVE → full Pro features
- Org B on Trial, trial_end = yesterday → no access
- Org A, PAST_DUE but within 7-day grace → still has access
- Cancelled subscription → access revoked

## Features

- Two synthetic orgs, two paid plans + one trial policy
- Signed billing webhooks (HMAC) with durable inbox
- Idempotent event processing + monotonic version protection
- Pure entitlement calculation (time-aware)
- Reconciliation endpoint for mismatches
- Organization-scoped queries

## APIs

- `GET /organizations/{id}/subscription`
- `GET /organizations/{id}/entitlements`
- `GET /organizations/{id}/features/{key}/access`
- `POST /webhooks/billing` (signed)
- `POST /admin/reconcile` (operator)

## Run in IntelliJ

1. Open project root (`pom.xml`)
2. JDK 17+
3. Run `SubscriptionAccessApplication`
4. H2: http://localhost:8080/h2-console → `jdbc:h2:mem:saas`

## Sample

```bash
# Check entitlements
curl http://localhost:8080/organizations/1/entitlements

# Feature access
curl http://localhost:8080/organizations/1/features/advanced_reports/access
```
