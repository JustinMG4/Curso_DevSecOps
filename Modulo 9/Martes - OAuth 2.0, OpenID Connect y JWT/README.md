# SecureOrders

Laboratorio monolítico de Spring Boot para OAuth 2.0, OpenID Connect, Authorization Code + PKCE, JWT, scopes, validación de audiencia y Bean Validation.

## Ejecutar

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=lab
```

Linux/macOS:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=lab
```

URL local: `http://localhost:8080`.

## Credenciales de laboratorio

SOLO LABORATORIO - NO PRODUCCIÓN.

| Usuario | Password |
|---|---|
| `alice` | `alice123` |
| `bob` | `bob123` |

## Cliente OAuth de Postman

| Campo | Valor |
|---|---|
| Grant Type | Authorization Code With PKCE |
| Auth URL | `http://localhost:8080/oauth2/authorize` |
| Token URL | `http://localhost:8080/oauth2/token` |
| Client ID | `postman-pkce` |
| Client Authentication | None |
| Redirect URI | `https://oauth.pstmn.io/v1/browser-callback` |

La aplicación también registra `https://oauth.pstmn.io/v1/callback` para compatibilidad con versiones de Postman que todavía usan ese callback.
| Code Challenge Method | S256 |
| Scope | `openid profile orders.read orders.write orders.cancel` |

## Endpoints

| Método | Ruta | Requisito |
|---|---|---|
| GET | `/actuator/health` | Público |
| GET | `/api/profile` | JWT válido |
| GET | `/api/orders` | `SCOPE_orders.read` |
| POST | `/api/orders` | `SCOPE_orders.write` |
| POST | `/api/orders/{id}/cancel` | `SCOPE_orders.cancel` |

## Tokens de práctica

Con perfil `lab`, ejecutar `GET /__lab/tokens` para obtener tokens de demostración: `valid`, `wrong-audience`, `missing-read-scope`, `missing-write-scope`, `cancel-scope`, `expired`.

## Verificación

```powershell
.\mvnw.cmd clean verify
```

El comando compila y prueba la solución, y también ejecuta `clean verify` sobre `student-starter/`.
