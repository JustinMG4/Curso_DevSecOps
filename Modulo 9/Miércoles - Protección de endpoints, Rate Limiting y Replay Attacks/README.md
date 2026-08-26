# SecureBank API - Laboratorio Miercoles Modulo 9

Laboratorio practico para estudiar Rate Limiting, Throttling y Replay Attacks en una API bancaria. Incluye dos aplicaciones ejecutables con el mismo dominio y endpoints:

- `01-securebank-vulnerable`: comportamiento vulnerable localizado con `TODO-WED-01` a `TODO-WED-05`.
- `02-securebank-secure`: solucion de referencia con `FIX-WED-01` a `FIX-WED-05`.

## Objetivos

- Controlar abuso de login mediante Rate Limiting.
- Limitar concurrencia en operaciones costosas con Throttling.
- Evitar replay financiero con `Idempotency-Key`.
- Convertir OTP en valores de un solo uso.
- Validar frescura y unicidad con Nonce + Timestamp.

## Arquitectura

```mermaid
flowchart TD
    Postman[Postman] --> API[SecureBank API Spring Boot]
    API --> Auth[Authentication and JWT]
    API --> MethodSecurity[@PreAuthorize scopes]
    API --> Business[Banking use cases]
    Business --> H2[(H2 business data)]
    API --> Controls[Temporary security controls]
    Controls --> Redis[(Redis)]
```

## Versiones utilizadas

- Java: 17 como `maven.compiler.release`.
- Spring Boot: 3.3.5.
- Maven: 3.9.x compatible.
- Bucket4j: 8.19.0, solo en la version segura.
- Resilience4j Bulkhead: 2.2.0, solo en la version segura.
- H2: gestionado por Spring Boot.
- Redis: `redis:7-alpine` via Docker Compose.

## Preparacion

Levantar Redis para la version segura:

```bash
docker compose up -d
```

Version vulnerable:

```bash
cd 01-securebank-vulnerable
mvn spring-boot:run
```

Version segura:

```bash
cd 02-securebank-secure
mvn spring-boot:run
```

Puertos:

- Vulnerable: `http://localhost:8081`
- Segura: `http://localhost:8082`
- Redis: `localhost:6379`

## Pruebas

```bash
cd 01-securebank-vulnerable
mvn test

cd ../02-securebank-secure
mvn test
```

## Endpoints principales

- `POST /api/auth/login`
- `POST /api/auth/otp/request`
- `POST /api/auth/reset-password`
- `GET /api/accounts/{accountId}/transactions`
- `POST /api/reports/account-statement`
- `POST /api/transfers`
- `POST /api/beneficiaries`

Todos los endpoints protegidos usan JWT y autorizacion visible mediante `@PreAuthorize`. El `SecurityFilterChain` solo define reglas generales: login, health, H2 console y autenticacion por defecto.

## Datos de laboratorio

- `alice / Alice123!` con cuenta `ACC-100` y saldo inicial `1000.00`.
- `bob / Bob123!` con cuenta `ACC-200` y saldo inicial `500.00`.

El perfil `lab` deja habilitado H2 console y devuelve el OTP en la respuesta para fines didacticos. Esto no debe trasladarse a produccion.

## Redis

Inspeccion rapida en laboratorio:

```bash
docker exec -it securebank-redis redis-cli
SCAN 0 MATCH securebank:*
```

Ejemplos de claves:

- `securebank:otp:alice`
- `securebank:nonce:<uuid>`

En entornos reales se prefiere `SCAN`; `KEYS securebank:*` solo es aceptable como comodidad en un laboratorio pequeno.

## Idea clave

Rate Limiting no equivale a Replay Protection. Dos requests pueden estar muy por debajo del limite y aun asi duplicar una transferencia si la operacion no es idempotente.
