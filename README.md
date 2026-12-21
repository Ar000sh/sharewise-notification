# sharewise-notification

The **notification** service of ShareWise ("shared expenses made simple"), moved out of the modulith in [`Ar000sh/sharewise`](https://github.com/Ar000sh/sharewise). Port **8085**, database `sharewise_notification`, image `ghcr.io/ar000sh/sharewise-notification`.

It keeps each person's inbox: it receives 17 message types of group, expense and settlement over RabbitMQ, stores one entry per person who should hear about it, and answers `/notifications`. It publishes nothing and asks no other service; the page looks up people's names itself.

How the module moved here: [design](https://github.com/Ar000sh/sharewise/blob/main/docs/specs/2026-12-21-move-notification/design.md) and [`docs/MOVING.md`](docs/MOVING.md).

## Set up

```sh
# next to the sharewise repository: CLAUDE.md and the docs read ../sharewise
git clone https://github.com/Ar000sh/sharewise.git
git clone https://github.com/Ar000sh/sharewise-notification.git
cd sharewise-notification && git config core.hooksPath .githooks
cd ../sharewise && docker compose up -d db keycloak rabbitmq
```

## Commands

```sh
./mvnw verify              # all tests (Docker must run), formatter, layer rules
./mvnw spring-javaformat:apply
./mvnw spring-boot:run     # on port 8085, against the local Postgres, Keycloak and RabbitMQ
```
