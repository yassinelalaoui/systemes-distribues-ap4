# AP4 — CQRS et Event Sourcing

Application Spring Boot et Axon de gestion de comptes. Le côté commande applique les règles métier et publie les événements. Les projections alimentent les requêtes et le flux SSE.

## Démarrage

Prérequis : Java 21, Maven et Docker Compose pour PostgreSQL et Axon Server.

```powershell
docker compose up -d --wait
mvn spring-boot:run
```

Pour utiliser Axon Server, définir `SPRING_PROFILES_ACTIVE=axonserver` et `AXON_SERVER_ENABLED=true` avant le lancement. Le profil `memory` permet un démarrage local éphémère.

- API et interface SSE : http://localhost:8066
- Swagger : http://localhost:8066/swagger-ui.html
- Axon Server : http://localhost:8024
- PgAdmin : http://localhost:8088

## API

- `POST /commands/account/add` crée et active un compte.
- `POST /commands/account/credit` et `/debit` modifient le solde.
- `PUT /commands/account/updateStatus` change le statut.
- `GET /commands/events/{accountId}` consulte les événements.
- `GET /queries/accounts` et `/queries/account/{accountId}` consultent les projections.
- `GET /queries/account/{accountId}/watch` ouvre le flux SSE.

Arrêter les services avec `docker compose down`.
