# Datasets de precarga

Esta carpeta contiene scripts SQL para precargar datos de la PoC.

## Cuándo ejecutar

Ejecuta los datasets después de levantar PostgreSQL y después de iniciar la aplicación al menos una vez, porque Flyway crea las tablas al arrancar Spring Boot.

## Uso manual recomendado

Desde la raíz del proyecto:

```bash
cd infrastructure/docker
docker compose up -d
cd ../..
mvn spring-boot:run
```

En otra terminal:

```bash
PGPASSWORD=payments psql -h localhost -U payments -d paymentsdb -f infrastructure/datasets/01_seed_payments.sql
```

En Windows PowerShell:

```powershell
$env:PGPASSWORD="payments"
psql -h localhost -U payments -d paymentsdb -f infrastructure/datasets/01_seed_payments.sql
```

## Datos incluidos

- `seed-pay-001`: pago aprobado.
- `seed-pay-002`: pago rechazado por riesgo.
