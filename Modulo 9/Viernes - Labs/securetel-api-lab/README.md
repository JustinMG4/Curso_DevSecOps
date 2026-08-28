# SecureTel Support API - Laboratorio Viernes Modulo 9

Laboratorio integrador de 2 horas y 30 minutos para demostrar que un JWT valido no garantiza autorizacion correcta. Incluye dos aplicaciones Spring Boot independientes:

- `vulnerable`: version de clase con fallas deliberadas y localizadas en `TODO-LAB-*`.
- `secure`: referencia final con las correcciones aplicadas.

## Requisitos

- Java 21
- Maven 3.9+
- Docker Desktop o Docker Compose
- Postman

## Iniciar PostgreSQL

Desde `securetel-api-lab`:

```bash
docker compose up -d
```

PostgreSQL queda disponible en `localhost:5432` con base de datos, usuario y password `securetel`.

## Ejecutar Vulnerable

```bash
cd vulnerable
mvn spring-boot:run
```

URL: `http://localhost:8080`

## Ejecutar Secure

```bash
cd secure
mvn spring-boot:run
```

URL: `http://localhost:8081`

## Credenciales Locales

| Usuario | Password | Rol |
|---|---|---|
| `agent01` | `Agent123!` | `ROLE_AGENT` |
| `agent02` | `Agent123!` | `ROLE_AGENT` |
| `supervisor01` | `Supervisor123!` | `ROLE_SUPERVISOR` |

Las contrasenas se documentan solo porque es un laboratorio local. En base de datos se guardan hashes BCrypt con cost factor explicito y salt aleatorio por hash.

## IDs Principales

| Recurso | ID | Asignacion |
|---|---:|---|
| Customer Ana Torres | `1` | Case `101`, agent01 |
| Customer Bruno Rojas | `2` | Case `102`, agent02 |
| SIM Swap | `501` | Customer `1`, Case `101`, PENDING |
| SIM Swap | `502` | Customer `2`, Case `102`, PENDING |

## Endpoints

- `POST /api/auth/login`
- `GET /api/customers/{customerId}`
- `GET /api/cases/{caseId}`
- `GET /api/cases/my`
- `POST /api/cases`
- `POST /api/sim-swaps`
- `GET /api/sim-swaps/{id}`
- `POST /api/sim-swaps/{id}/approve`
- `GET /actuator/health`

## Postman

Importar:

- `postman/SecureTel-Lab.postman_collection.json`
- `postman/SecureTel-Local.postman_environment.json`

Para probar `secure`, cambiar `baseUrl` a `http://localhost:8081`.

## Resetear Base de Datos

```bash
docker compose down -v
docker compose up -d
```

Cada aplicacion recrea esquema y seed al iniciar para mantener IDs predecibles.

## Estructura

```text
securetel-api-lab/
├── docker-compose.yml
├── docs/
├── postman/
├── secure/
└── vulnerable/
```

La guia principal del instructor esta en `docs/INSTRUCTOR_GUIDE.md`.
