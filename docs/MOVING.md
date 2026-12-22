# Moving the notification module into this repository

The full guide with the reasons: `../sharewise/docs/moving/README.md`. This is the checklist for **notification**.

- [x] Set up once: both repositories side by side, `git config core.hooksPath .githooks`, `docker compose up -d db keycloak rabbitmq` in `sharewise`.
- [x] The messages of this service read in `../sharewise/docs/specs/2026-12-20-microservices-tooling/messages.md` (agreed 21.12); a change goes there by pull request, with the other side's yes.
  - publishes: nothing
  - consumes: 17 types: 13 as today, plus `group.member-left`, `expense.rejected`, `settlement.payment-not-recorded` and `group.membership-change-refused`
- [x] The module's packages copied from `../sharewise/backend/src/main/java/de/hsh/favs/sharewise/notification/` into `src/main/java/de/hsh/favs/sharewise/notification/`, the tests likewise, what it uses from `shared` copied in.
- [x] Its migrations from `../sharewise/backend/src/main/resources/db/migration/notification/` into `src/main/resources/db/migration/` (after `V1`, numbers kept).
- [x] Every call across the module border replaced (a command and reply, a read copy, or the page asking through the gateway); every event for others sent with `Outbox`; every listener for others' events a `MessageHandler`, its type under `sharewise.messaging.consumes`.
- [x] A change to this service's HTTP paths (e.g. 202 instead of 201): a pull request to `../sharewise/docs/api/openapi.yaml` first, the gateway's contract for all services.
- [x] The ping example removed (`PingService`, `PingHandler`, `PingRoundTripTest`, `notification.pinged`).
- [ ] `./mvnw verify` green, pull request, merged.
- [ ] In `sharewise`, one pull request: the modulith side, the module deleted from `backend/`, the tag in `deploy/services/services.env`, the compose entries, the gateway route; the e2e run green.
- [ ] After that merge: the `production-reset` workflow (app data reset, logins kept).

notification no longer asks group for members or names: they travel in the events (groupName, activeMembers). It sends nothing, but the library's relay still runs, so the (empty) `outbox` table stays.
