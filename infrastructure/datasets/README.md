# Datasets de precarga

Esta carpeta contiene scripts SQL para precargar datos de la PoC.

## Cuándo ejecutar

La aplicación usa Flyway para crear las tablas. Por eso el dataset debe cargarse después de que Spring Boot haya arrancado correctamente al menos una vez.

## Uso recomendado: mediante Docker Compose

No necesitas instalar `psql` en el host.

1. Levanta la infraestructura:

```bash
cd infrastructure/docker
docker compose up -d
```

2. Desde la raíz del proyecto inicia la aplicación:

```bash
mvn spring-boot:run
```

3. En otra terminal carga los datos usando el servicio `seed-data` definido en el mismo Compose:

```bash
cd infrastructure/docker
docker compose --profile seed run --rm seed-data
```

El servicio espera a que exista la tabla `payments` y falla con un mensaje claro si Flyway todavía no ha creado el esquema.

## Datos incluidos

- `seed-pay-001`: pago aprobado.
- `seed-pay-002`: pago rechazado por riesgo.
