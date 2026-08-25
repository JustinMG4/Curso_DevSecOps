# Matriz JWT

| Control | Pregunta | Falla esperada |
|---|---|---|
| Firma | ¿Fue firmado por una clave confiable? | 401 |
| `alg` | ¿Usa el algoritmo esperado RS256? | 401 |
| `iss` | ¿Quién emitió el token? | 401 |
| `aud` | ¿Fue emitido para SecureOrders? | 401 |
| `exp` | ¿Sigue vigente? | 401 |
| `nbf` | ¿Ya puede utilizarse? | 401 |
| `scope` | ¿Puede ejecutar esta operación? | 403 |

Regla central:

```text
Token firmado
    !=
Token válido para esta API
    !=
Permiso para cualquier operación
```

`aud` se valida durante la autenticación del JWT. Los scopes se evalúan después, con `@PreAuthorize`.
