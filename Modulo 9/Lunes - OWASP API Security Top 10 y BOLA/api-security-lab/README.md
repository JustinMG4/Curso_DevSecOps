# Laboratorio OWASP API Security: BOLA, BFLA y autorización

Este proyecto es un laboratorio educativo reproducible para demostrar que autenticación no implica autorización. La API contiene vulnerabilidades deliberadas y endpoints seguros equivalentes para enseñar ataque, análisis, corrección y retest en una sesión práctica de dos horas.

```text
LABORATORIO EDUCATIVO.
NO reutilizar esta configuración en producción.
```

## Qué enseña el laboratorio

| Tema | Qué se observa |
|---|---|
| OWASP API Security | Riesgos frecuentes en APIs desde ejemplos ejecutables. |
| BOLA | Un JWT válido no impide acceder a objetos ajenos si falta autorización por objeto. |
| BFLA | Una URL `/admin` no protege una función administrativa. |
| Object-Level Authorization | El backend debe validar `objectId + authenticatedUserId`. |
| Function-Level Authorization | El backend debe validar si el rol puede ejecutar la función. |
| Data Exposure | Estar autorizado sobre un objeto no autoriza todas sus propiedades. |
| Trust Boundaries | `userId` enviado por el cliente no es identidad confiable. |
| Authentication vs Authorization | Autenticación responde quién eres; autorización responde qué puedes hacer. |

## Levantar proyecto

```bash
mvn clean spring-boot:run
```

La aplicación escucha localmente en `http://localhost:8080` y en `127.0.0.1`.

## Swagger

```text
http://localhost:8080/swagger-ui.html
```

## H2 Console

```text
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:api_security_lab
User: sa
Password: <vacío>
```

H2 está habilitado solo para desarrollo/laboratorio.

## Usuarios

| Usuario | ID | Password | Rol |
|---|---:|---|---|
| alice | 1001 | alice123 | USER |
| bob | 1002 | bob123 | USER |
| admin | 9001 | admin123 | ADMIN |

## Datos principales

| Recurso | Alice | Bob |
|---|---|---|
| Orders | 10, 12 | 11, 13 |
| Documents | 501, 503 | 502 |

## Rutas de laboratorio

| Escenario | Vulnerable | Seguro |
|---|---|---|
| BOLA GET orden | `GET /api/orders/{id}` | `GET /api/orders/secure/{id}` |
| BOLA PUT orden | `PUT /api/orders/{id}/shipping-address` | `PUT /api/orders/secure/{id}/shipping-address` |
| BOLA DELETE orden | `DELETE /api/orders/{id}` | `DELETE /api/orders/secure/{id}` |
| URL con múltiples IDs | `GET /api/users/{userId}/orders/{orderId}` | `GET /api/users/{userId}/orders/secure/{orderId}` |
| BOLA documentos | `GET /api/documents/{id}` | `GET /api/documents/secure/{id}` |
| BFLA | `DELETE /api/admin/users/{id}` | `DELETE /api/admin/secure/users/{id}` |
| Exposición de propiedades | `GET /api/profile/{id}` | `GET /api/profile/secure/{id}` |
| Confianza en cliente | `GET /api/orders/{id}/client-trust?userId=...` | Usar identidad del JWT, no query param. |

## Estrategia de variantes

El markdown fuente propone ramas como `demo-vulnerable`, `demo-fixed`, `guided-start` y `guided-solution`. En esta auditoría no se crearon ramas porque no se deben hacer commits ni push; la estrategia equivalente usada es mantener rutas vulnerables y rutas `/secure/...` en el mismo working tree.

Para preparar ramas reales más adelante, crear cada rama desde este estado verificado y retirar de cada variante las rutas o documentos que no correspondan al momento pedagógico. No usar flags booleanos para alternar seguridad durante la clase.

## Demo mínima

1. Login Alice: `POST /api/auth/login` con `alice/alice123`.
2. Alice lee su orden: `GET /api/orders/10` devuelve `200`.
3. Alice cambia solo el ID: `GET /api/orders/11` devuelve `200` con datos de Bob.
4. Alice prueba la versión segura: `GET /api/orders/secure/11` devuelve `404`.
5. Alice sigue pudiendo leer su recurso: `GET /api/orders/secure/10` devuelve `200`.

## Respuestas HTTP

| Código | Uso en el laboratorio |
|---|---|
| 200 | Operación permitida con respuesta. |
| 204 | Operación aceptada sin cuerpo, como `DELETE`. |
| 400 | Payload inválido. |
| 401 | No hay autenticación válida. |
| 403 | Usuario autenticado sin permiso de función, por ejemplo BFLA corregido. |
| 404 | Recurso inexistente o recurso ajeno ocultado para no revelar existencia. |

## Aviso

Este proyecto contiene vulnerabilidades deliberadas. Utilizar únicamente con fines educativos y en un entorno local. No usar datos reales, secretos reales ni exponer el laboratorio a Internet.
