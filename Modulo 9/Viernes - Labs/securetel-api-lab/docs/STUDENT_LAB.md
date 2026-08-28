# SecureTel Support API - Guia Del Estudiante

Vas a revisar una API interna de soporte para una empresa ficticia de telecomunicaciones. La API autentica correctamente con Spring Security, BCrypt y JWT, pero contiene fallas deliberadas de autorizacion y diseno.

## Objetivo

Demostrar por que un JWT valido no significa que el usuario tenga permiso sobre cualquier recurso u operacion.

## Preparacion

```bash
docker compose up -d
cd vulnerable
mvn spring-boot:run
```

Importa la coleccion Postman y usa `baseUrl=http://localhost:8080`.

## Credenciales

| Usuario | Password | Rol |
|---|---|---|
| `agent01` | `Agent123!` | Agente |
| `agent02` | `Agent123!` | Agente |
| `supervisor01` | `Supervisor123!` | Supervisor |

## Arquitectura

La aplicacion separa controladores, servicios, DTOs, repositorios, entidades, seguridad y excepciones. Los controladores no contienen logica de negocio; las decisiones importantes viven en servicios y anotaciones `@PreAuthorize`.

## Actividades

| Bloque | Que probar | Pregunta guia | Criterio de exito |
|---|---|---|---|
| BOLA | `agent01` consulta Case `102` | Si el JWT es valido, ¿por que el recurso sigue siendo ajeno? | La correccion debe ocultar el recurso con `404`. |
| Function Authorization | `agent01` intenta aprobar SIM Swap | ¿La autenticacion alcanza para ejecutar funciones sensibles? | Solo supervisor puede aprobar. |
| Replay | Repetir una aprobacion critica | ¿Que identifica una ejecucion ya procesada? | La repeticion debe rechazarse. |
| User-Agent | Bloquear y falsificar el header | ¿Quien controla este header? | Debe entenderse como control complementario, no identidad. |
| Validation | Enviar datos invalidos | ¿Validacion es lo mismo que autorizacion? | Datos invalidos deben producir `400`. |

## Datos Para Pruebas

- Case `101`: asignado a `agent01`.
- Case `102`: asignado a `agent02`.
- SIM Swap `501`: pendiente.
- SIM Swap `502`: pendiente.

## Cierre

Al final deberias poder explicar:

- Por que JWT valido no implica ownership.
- Por que `@PreAuthorize` protege funciones, pero no reemplaza reglas de objeto.
- Por que `Idempotency-Key` reduce replay en operaciones criticas.
- Por que `User-Agent` puede falsificarse.
- Por que Bean Validation valida forma, no permisos.
