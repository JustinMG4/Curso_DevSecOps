# Conceptos repasados — SecureOrders

Este documento resume qué enseña el laboratorio SecureOrders, por qué existe cada concepto y dónde se puede ver en el código. La idea no es memorizar endpoints: es entender el flujo completo desde OAuth 2.0 hasta la autorización fina de una API protegida con JWT.

## Ruta rápida del sistema

```text
Usuario
  ↓
Postman como cliente OAuth
  ↓
Authorization Server interno
  /oauth2/authorize
  /oauth2/token
  ↓
Access Token JWT firmado con RS256
  ↓
Resource Server / API
  /api/profile
  /api/orders
  ↓
Spring Security valida token, audience y scopes
  ↓
Controller → Service → Repository
```

## Mapa de código

| Tema | Archivo | Qué mirar |
|---|---|---|
| Authorization Server | `src/main/java/com/example/secureorders/config/AuthorizationServerConfig.java` | Registro del cliente OAuth, PKCE, scopes, redirect URIs, emisión de tokens, llaves RSA |
| Resource Server / API Security | `src/main/java/com/example/secureorders/config/SecurityConfig.java` | Reglas generales HTTP, `@EnableMethodSecurity`, validación JWT en la API |
| Validación JWT | `src/main/java/com/example/secureorders/security/JwtValidationConfig.java` | Validación de issuer y audience usando `JwtDecoder` |
| Audience | `src/main/java/com/example/secureorders/security/AudienceValidator.java` | Valida que `aud` contenga `secure-orders-api` |
| Perfil autenticado | `src/main/java/com/example/secureorders/controller/ProfileController.java` | Uso de `@AuthenticationPrincipal Jwt` |
| Pedidos | `src/main/java/com/example/secureorders/controller/OrderController.java` | Endpoints protegidos con scopes mediante `@PreAuthorize` |
| Lógica de negocio | `src/main/java/com/example/secureorders/service/OrderService.java` | Crear, listar y cancelar pedidos |
| Persistencia del lab | `src/main/java/com/example/secureorders/repository/InMemoryOrderRepository.java` | Repositorio en memoria para no distraer con base de datos |
| DTO de entrada | `src/main/java/com/example/secureorders/dto/CreateOrderRequest.java` | Bean Validation con `@NotBlank` y `@Positive` |
| Tokens didácticos | `src/main/java/com/example/secureorders/lab/LabTokenController.java` | Endpoint `/__lab/tokens`, solo con profile `lab` |

## OAuth 2.0

OAuth 2.0 es un framework de autorización delegada. En este laboratorio permite que un cliente, Postman, obtenga un Access Token para llamar una API sin manejar directamente una sesión interna de la API.

En el código se ve en:

```java
RegisteredClient postmanClient = RegisteredClient.withId(UUID.randomUUID().toString())
        .clientId("postman-pkce")
        .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
        .scope("orders.read")
        .scope("orders.write")
        .scope("orders.cancel")
        .build();
```

Ubicación:

```text
AuthorizationServerConfig.java
```

Razón de ser:

```text
No se entrega usuario/contraseña a la API.
El cliente obtiene un token con permisos acotados.
La API decide si acepta o rechaza ese token.
```

## OpenID Connect

OpenID Connect agrega identidad sobre OAuth 2.0. En el laboratorio se habilita con:

```java
http.getConfigurer(OAuth2AuthorizationServerConfigurer.class)
        .oidc(Customizer.withDefaults());
```

También se registran scopes OIDC:

```java
.scope(OidcScopes.OPENID)
.scope(OidcScopes.PROFILE)
```

Qué enseña:

```text
OAuth 2.0 responde: ¿qué puede hacer el cliente?
OIDC responde además: ¿quién es el usuario autenticado?
```

Punto clave:

```text
Access Token -> se usa contra la API.
ID Token     -> se usa por el cliente para conocer identidad.
```

Un ID Token no debe usarse como si fuera Access Token.

## Authorization Code + PKCE

PKCE protege el flujo Authorization Code en clientes públicos. Postman genera un `code_verifier`, calcula un `code_challenge` y manda el challenge en `/oauth2/authorize`. Luego reclama el token enviando el authorization code y el verifier original en `/oauth2/token`.

En nuestro backend no se calcula PKCE manualmente. Se exige con:

```java
.clientSettings(ClientSettings.builder().requireProofKey(true).build())
```

Razón de ser:

```text
Si alguien roba solo el authorization code, no puede reclamar el token.
Le falta el code_verifier.
```

Flujo conceptual:

```text
Postman crea code_verifier
  ↓
Postman calcula code_challenge = BASE64URL(SHA256(code_verifier))
  ↓
GET /oauth2/authorize envía code_challenge
  ↓
Spring guarda el challenge asociado al authorization code
  ↓
POST /oauth2/token envía code + code_verifier
  ↓
Spring recalcula el challenge y compara
```

Dónde están los endpoints OAuth:

```java
OAuth2AuthorizationServerConfiguration.applyDefaultSecurity(http);
```

Esa línea registra endpoints de Spring Authorization Server como:

```text
/oauth2/authorize
/oauth2/token
/oauth2/jwks
/.well-known/openid-configuration
```

No existen como `@RestController` del proyecto. Son filtros de Spring Security.

## JWT

JWT es el formato del token. El laboratorio usa Access Tokens firmados con RS256.

Claims importantes:

| Claim | Qué significa |
|---|---|
| `iss` | Quién emitió el token |
| `sub` | Sujeto autenticado |
| `aud` | Destinatario del token |
| `exp` | Fecha de expiración |
| `iat` | Fecha de emisión |
| `nbf` | No usar antes de esta fecha |
| `jti` | Identificador único del token |
| `scope` | Permisos concedidos |

Frase clave:

```text
Decodificar un JWT no significa validarlo.
```

## Firma RS256 y JWK

El laboratorio no usa un secret HS256 como solución principal. Usa un par de claves RSA.

En el código:

```java
@Bean
RSAKey rsaKey() {
    KeyPair keyPair = generateRsaKey();
    return new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
            .privateKey((RSAPrivateKey) keyPair.getPrivate())
            .keyID(UUID.randomUUID().toString())
            .build();
}
```

Ubicación:

```text
AuthorizationServerConfig.java
```

Qué hace:

```text
Clave privada -> firma tokens.
Clave pública -> valida tokens.
JWK Set       -> publica la clave pública.
```

Para el laboratorio, la clave vive en memoria y se regenera al arrancar. En producción debería vivir en un keystore, KMS, Vault o secret manager con rotación.

## Audience

`aud` significa audiencia: para quién fue emitido el token.

En este laboratorio la API espera:

```text
secure-orders-api
```

Código:

```java
public class AudienceValidator implements OAuth2TokenValidator<Jwt> {
    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        if (jwt.getAudience().contains(expectedAudience)) {
            return OAuth2TokenValidatorResult.success();
        }
        return OAuth2TokenValidatorResult.failure(error);
    }
}
```

Razón de ser:

```text
Un token firmado puede ser auténtico, pero no necesariamente emitido para esta API.
```

Resultado esperado:

```text
audience incorrecta -> 401
```

## Issuer

`iss` indica quién emitió el token. La API valida que el issuer sea el esperado:

```java
JwtValidators.createDefaultWithIssuer(ISSUER)
```

Ubicación:

```text
JwtValidationConfig.java
```

Razón de ser:

```text
La API no debe aceptar tokens emitidos por cualquier servidor.
```

## Scopes

Los scopes representan permisos concedidos al cliente.

En el token pueden verse así:

```json
{
  "scope": "orders.read orders.write"
}
```

Spring Security normalmente los transforma en authorities:

```text
SCOPE_orders.read
SCOPE_orders.write
```

Por eso los endpoints usan:

```java
@PreAuthorize("hasAuthority('SCOPE_orders.read')")
```

Ejemplos:

| Endpoint | Scope requerido |
|---|---|
| `GET /api/orders` | `orders.read` |
| `POST /api/orders` | `orders.write` |
| `POST /api/orders/{id}/cancel` | `orders.cancel` |

Resultado esperado:

```text
Token válido sin scope suficiente -> 403
```

## 401 vs 403

| Código | Significado | Ejemplo |
|---|---|---|
| 401 | El token no fue aceptado como autenticación válida | Sin token, token expirado, firma inválida, issuer inválido, audience inválida |
| 403 | El token es válido, pero no tiene permiso suficiente | Token válido sin `orders.read` intentando listar pedidos |

Regla mental:

```text
401 -> problema de autenticación/token.
403 -> problema de autorización/permisos.
```

## Method Security con `@PreAuthorize`

La autorización fina vive cerca del endpoint:

```java
@GetMapping
@PreAuthorize("hasAuthority('SCOPE_orders.read')")
public List<OrderResponse> findAll() {
    return orderService.findAll();
}
```

Razón de ser:

```text
La política queda explícita en la operación que protege.
El Controller no implementa ifs manuales de seguridad.
Spring decide antes de ejecutar el método.
```

Se habilita con:

```java
@EnableMethodSecurity
```

Ubicación:

```text
SecurityConfig.java
```

## Controller, Service y Repository

El laboratorio refuerza separación de responsabilidades.

```text
Controller -> HTTP
Service    -> reglas de negocio
Repository -> persistencia
DTO        -> contrato de entrada/salida
```

Ejemplo correcto:

```java
@PostMapping
public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
    OrderResponse response = orderService.create(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}
```

La creación real vive en:

```java
public OrderResponse create(CreateOrderRequest request) {
    Order order = new Order(null, request.product(), request.quantity(), OrderStatus.PENDING);
    return toResponse(orderRepository.save(order));
}
```

Ubicación:

```text
OrderController.java
OrderService.java
OrderRepository.java
InMemoryOrderRepository.java
```

## DTO y Bean Validation

No se usa la entidad de dominio como request HTTP. Se usa un DTO:

```java
public record CreateOrderRequest(
        @NotBlank String product,
        @Positive Integer quantity
) {}
```

Razón de ser:

```text
El contrato HTTP no debe acoplarse directamente al modelo interno.
La entrada debe validarse antes de llegar a la regla de negocio.
```

Resultado esperado:

```text
quantity = -5 -> 400
```

## Endpoint `/__lab/tokens`

Este endpoint existe solo para el laboratorio:

```java
@RestController
@Profile("lab")
@RequestMapping("/__lab/tokens")
public class LabTokenController {
    @GetMapping
    public Map<String, String> tokens() {
        return labTokenService.allTokens();
    }
}
```

Qué hace:

```text
Genera tokens controlados para probar escenarios de seguridad sin repetir todo el flujo OAuth.
```

Casos que entrega:

```text
valid
wrong-audience
missing-read-scope
missing-write-scope
cancel-scope
expired
```

Importante:

```text
No es producción.
No reemplaza OAuth.
Es una herramienta didáctica para acelerar la práctica guiada.
```

## Postman en el laboratorio

Postman cumple dos roles:

1. Cliente OAuth real para Authorization Code + PKCE.
2. Cliente HTTP para probar la API con distintos tokens.

Configuración relevante:

```text
Auth URL: http://localhost:8080/oauth2/authorize
Token URL: http://localhost:8080/oauth2/token
Client ID: postman-pkce
Redirect URI: https://oauth.pstmn.io/v1/browser-callback
Scope: openid profile orders.read orders.write orders.cancel
PKCE: S256
```

Postman genera el `code_verifier` y el `code_challenge`. El backend solo exige y valida PKCE.

## Principios SOLID aplicados

| Principio | Aplicación en el lab |
|---|---|
| SRP | `AudienceValidator` solo valida audience; `OrderService` maneja negocio; `OrderController` maneja HTTP |
| DIP | `OrderService` depende de `OrderRepository`, no de la implementación concreta |
| Separación pragmática | No se crean interfaces innecesarias fuera de las que ayudan al diseño del laboratorio |

## Ideas que deben quedar claras

- OAuth 2.0 trata principalmente de autorización delegada.
- OpenID Connect agrega identidad sobre OAuth 2.0.
- PKCE protege el intercambio del authorization code.
- Un JWT firmado no es automáticamente válido para cualquier API.
- `aud` se valida durante la validación del token, no con `@PreAuthorize`.
- Los scopes se validan como authorities, por ejemplo `SCOPE_orders.read`.
- `401` significa token no aceptado; `403` significa token válido pero permiso insuficiente.
- El Controller coordina HTTP; el Service ejecuta reglas de negocio.
- Seguridad también incluye validar entrada, no solo validar JWT.

## Checklist de comprensión

- [ ] Puedo explicar la diferencia entre Access Token e ID Token.
- [ ] Puedo explicar por qué PKCE necesita `code_challenge` y `code_verifier`.
- [ ] Puedo ubicar dónde se exige PKCE en el backend.
- [ ] Puedo ubicar dónde se registran los endpoints OAuth/OIDC.
- [ ] Puedo explicar por qué `audience incorrecta` produce 401.
- [ ] Puedo explicar por qué `scope insuficiente` produce 403.
- [ ] Puedo justificar por qué la lógica de negocio no vive en el Controller.
- [ ] Puedo explicar por qué usamos DTOs y Bean Validation.
