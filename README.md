# Payment 3Factor App PoC - Java 25 + Spring Boot

PoC de **3Factor App inspirada en Hasura** aplicada a **payment processing**. El objetivo es demostrar cómo combinar API-first, estado persistente, eventos confiables y procesamiento asíncrono usando Java 25, Spring Boot, PostgreSQL, GraphQL, REST, arquitectura hexagonal y DDD.

> Hasura describe 3Factor App como: **Realtime GraphQL**, **Reliable Eventing** y **Async Serverless**. En esta PoC se implementa con GraphQL/REST como API, PostgreSQL + Outbox para eventing confiable y un worker asíncrono programado que simula el procesamiento serverless.

## Funcionalidad

La PoC permite crear pagos y procesarlos de forma asíncrona:

1. El cliente crea un pago por REST o GraphQL.
2. El microservicio guarda el agregado `Payment` con estado `PENDING`.
3. En la misma transacción se registra un evento `PaymentCreated` en la tabla `outbox_events`.
4. Un worker asíncrono lee eventos pendientes.
5. El worker calcula un score simple de riesgo.
6. El pago cambia a `APPROVED` o `REJECTED`.
7. El estado puede consultarse por REST o GraphQL.

## Mapeo a 3Factor App

| Factor Hasura | Implementación en esta PoC |
|---|---|
| Realtime GraphQL | Endpoint `/graphql` para consultas y mutaciones. Para PoC local se consulta el estado actualizado del pago después del procesamiento async. |
| Reliable Eventing | Patrón Outbox en PostgreSQL. El evento se persiste en la misma transacción que el pago. |
| Async Serverless | Worker asíncrono idempotente que procesa eventos pendientes. En cloud puede desplegarse como Cloud Run Job, Function o worker separado. |

## Arquitectura

```mermaid
flowchart TD
    C[Cliente / Postman / Frontend] --> REST[REST Controller]
    C --> GQL[GraphQL Controller]
    REST --> APP[Application Service]
    GQL --> APP
    APP --> DOMAIN[Payment Aggregate]
    APP --> REPO[PaymentRepository Port]
    APP --> OUTBOX[OutboxEvent Port]
    REPO --> JPA[JPA Persistence Adapter]
    OUTBOX --> OUTBOXAD[Outbox Adapter]
    JPA --> DB[(PostgreSQL)]
    OUTBOXAD --> DB
    DB --> WORKER[Async Worker]
    WORKER --> RISK[Risk Evaluation]
    WORKER --> JPA
```

## Estructura del proyecto

```text
payment-3factor-app/
├── pom.xml
├── README.md
├── src/main/java/com/example/payment3factor
│   ├── domain
│   │   ├── model
│   │   ├── event
│   │   └── exception
│   ├── application
│   │   ├── port/in
│   │   ├── port/out
│   │   └── service
│   ├── infrastructure
│   │   ├── adapter/in/rest
│   │   ├── adapter/in/graphql
│   │   ├── adapter/out/persistence
│   │   ├── adapter/out/event
│   │   └── adapter/out/worker
│   └── config
├── src/main/resources
│   ├── application.yml
│   ├── graphql/schema.graphqls
│   └── db/migration
└── infrastructure
    ├── docker
    │   ├── docker-compose.yml
    │   └── Dockerfile
    ├── datasets
    │   ├── README.md
    │   └── 01_seed_payments.sql
    ├── requests
    │   └── create-payment.http
    └── postman
        └── payment-3factor-app.postman_collection.json
```

## Código principal

### Domain

- `Payment`: agregado principal del dominio.
- `Money`: value object para monto y moneda.
- `PaymentStatus`: `PENDING`, `APPROVED`, `REJECTED`.
- `PaymentCreatedEvent`: evento de dominio serializado en outbox.

### Application

- `CreatePaymentUseCase`: puerto de entrada para crear pagos.
- `GetPaymentQuery`: puerto de entrada para consultar pagos.
- `PaymentRepositoryPort`: puerto de salida para persistencia.
- `OutboxEventPort`: puerto de salida para eventing confiable.
- `PaymentApplicationService`: orquesta la creación del pago y el registro del evento en la misma transacción.

### Infrastructure

- `PaymentRestController`: API REST `/payments/v1/payments`.
- `PaymentGraphqlController`: API GraphQL `/graphql`.
- `PaymentPersistenceAdapter`: implementación JPA del repositorio.
- `OutboxEventAdapter`: registra eventos en `outbox_events`.
- `PaymentAsyncWorker`: procesa eventos pendientes y actualiza el estado del pago.

## Levantar infraestructura

Requisitos:

- Docker Desktop o Docker Engine con Docker Compose v2
- Java 25
- Maven 3.9.x+

La infraestructura local está completamente declarada en `infrastructure/docker/docker-compose.yml`. No es necesario instalar PostgreSQL, pgAdmin ni `psql` en el host.

> **Importante si ejecutaste una versión anterior de esta PoC:** PostgreSQL 18 cambió la ubicación recomendada de `PGDATA`. El Compose anterior montaba el volumen en `/var/lib/postgresql/data`; el Compose corregido lo monta en `/var/lib/postgresql`. Elimina una sola vez el volumen creado con la configuración anterior antes de levantar nuevamente la infraestructura.

```bash
cd infrastructure/docker
docker compose down -v
docker compose up -d
```

Verifica el estado:

```bash
docker compose ps
```

`postgres` debe aparecer como `healthy` y `pgadmin` como `Up`.

Servicios:

| Servicio | URL / Puerto | Credenciales |
|---|---|---|
| PostgreSQL 18.4 | localhost:5432 | payments / payments |
| pgAdmin 4 9.17 | http://localhost:5050 | admin@example.com / admin |

Los puertos pueden cambiarse sin editar el YAML:

```bash
POSTGRES_PORT=5433 PGADMIN_PORT=5051 docker compose up -d
```

## Ejecutar el proyecto

> **Spring Boot 4:** esta versión usa Jackson 3 (`tools.jackson.*`). El proyecto ya está migrado a `JsonMapper` de Jackson 3 y usa `spring-boot-starter-webmvc` para Spring MVC y `spring-boot-starter-flyway` para habilitar las migraciones Flyway en Spring Boot 4.

Desde la raíz del proyecto:

```bash
mvn clean spring-boot:run
```

La aplicación queda disponible en:

```text
http://localhost:8080
```

GraphiQL:

```text
http://localhost:8080/graphiql
```

URL:
```text
http://localhost:8080/graphql
```

Health check:

```bash
curl http://localhost:8080/actuator/health
```

## Request / Response REST

### Crear pago

```bash
curl -X POST http://localhost:8080/payments/v1/payments \
  -H "Content-Type: application/json" \
  -d '{
    "externalId": "pay-001",
    "debtorAccount": "001-000123",
    "creditorAccount": "001-000456",
    "amount": 1200.50,
    "currency": "PEN",
    "description": "Pago de prueba 3Factor"
  }'
```

Respuesta inicial:

```json
{
  "id": "...",
  "externalId": "pay-001",
  "debtorAccount": "001-000123",
  "creditorAccount": "001-000456",
  "amount": 1200.50,
  "currency": "PEN",
  "status": "PENDING",
  "description": "Pago de prueba 3Factor",
  "riskScore": null
}
```

Después de unos segundos, el worker procesa el evento:

```bash
curl http://localhost:8080/payments/v1/payments
```

Respuesta esperada:

```json
[
  {
    "externalId": "pay-001",
    "status": "APPROVED",
    "riskScore": 20
  }
]
```

## Request GraphQL

### Crear pago

```graphql
mutation {
  createPayment(input: {
    externalId: "gql-pay-001",
    debtorAccount: "001-000123",
    creditorAccount: "001-000456",
    amount: "6400.00",
    currency: "USD",
    description: "Pago GraphQL"
  }) {
    id
    externalId
    status
    amount
    currency
    riskScore
  }
}
```

### Consultar pagos

```graphql
query {
  payments {
    id
    externalId
    amount
    currency
    status
    riskScore
    createdAt
    updatedAt
  }
}
```

## Probar GraphQL en Postman

El endpoint GraphQL es:

```text
POST http://localhost:8080/graphql
```

Importa la colección incluida en:

```text
infrastructure/postman/payment-3factor-app.postman_collection.json
```

La carpeta **GraphQL** de la colección incluye tres requests listos para ejecutar:

1. `Create payment`
2. `List payments`
3. `Get payment by ID`

El request `Create payment` genera un `externalId` distinto en cada ejecución usando `{{$guid}}` y guarda automáticamente el `id` retornado en la variable de colección `paymentId`, que luego utiliza `Get payment by ID`.

Si quieres crear el request manualmente en Postman, usa método `POST`, URL `http://localhost:8080/graphql`, header `Content-Type: application/json` y un body **raw / JSON** como este:

```json
{
  "query": "mutation CreatePayment($input: PaymentInput!) { createPayment(input: $input) { id externalId amount currency status riskScore } }",
  "variables": {
    "input": {
      "externalId": "gql-manual-001",
      "debtorAccount": "001-000123",
      "creditorAccount": "001-000456",
      "amount": "6400.00",
      "currency": "USD",
      "description": "Pago GraphQL"
    }
  }
}
```

La creación devuelve inicialmente `PENDING`. El worker asíncrono procesa el outbox y, después del intervalo configurado, el pago pasa a `APPROVED` o `REJECTED`. Ejecuta luego `Get payment by ID` o `List payments` para ver el resultado.

También puedes usar GraphiQL en:

```text
http://localhost:8080/graphiql
```

## Datasets

La carpeta `infrastructure/datasets` contiene:

- `01_seed_payments.sql`: pagos de ejemplo.
- `README.md`: instrucciones de carga.

El Compose incluye el servicio utilitario `seed-data`, por lo que **no necesitas instalar `psql` en tu máquina**. Primero levanta PostgreSQL y arranca la aplicación para que Flyway cree el esquema:

```bash
cd infrastructure/docker
docker compose up -d
cd ../..
mvn spring-boot:run
```

Luego, desde otra terminal:

```bash
cd infrastructure/docker
docker compose --profile seed run --rm seed-data
```

El script es idempotente (`ON CONFLICT DO NOTHING`), por lo que puede ejecutarse más de una vez.
