# Guía del Estudiante

## Objetivo

Completar un monolito Spring Boot que valida JWT emitidos por su Authorization Server interno y protege operaciones con scopes OAuth 2.0.

## Ciclo de trabajo

```text
REQUEST
   ↓
OBSERVAR
   ↓
HIPÓTESIS
   ↓
CAMBIO
   ↓
RETEST
```

## Reglas

- Trabajar en `student-starter/`.
- No modificar internals del Authorization Server.
- Mantener Controllers delgados.
- Poner reglas de negocio en Services.
- Usar DTOs para entrada y salida HTTP.
- No parsear JWT manualmente con `split`, `Base64` o lógica propia.

## Archivos principales

| Archivo | Propósito |
|---|---|
| `security/JwtValidationConfig.java` | Validación de JWT |
| `security/AudienceValidator.java` | Validación de audiencia |
| `controller/OrderController.java` | HTTP y autorización por método |
| `service/OrderService.java` | Reglas de negocio |
| `dto/CreateOrderRequest.java` | Validación de entrada |

## Arranque del starter

```powershell
cd student-starter
mvn spring-boot:run -Dspring-boot.run.profiles=lab
```
