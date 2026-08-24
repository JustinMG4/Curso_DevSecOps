# Guía del participante

Usa esta guía para observar, clasificar y corregir fallos de autorización. No contiene soluciones directas.

## Modelo mental

```text
REQUEST -> ¿Quién eres? -> ¿Qué quieres hacer? -> ¿Sobre qué objeto? -> ¿Tienes permiso sobre ESTE objeto?
```

## Matriz de análisis

```text
Usuario autenticado:
Acción:
Objeto:
Propietario:
Resultado esperado:
Resultado obtenido:
Control faltante:
Impacto:
Mitigación:
Prueba posterior a la corrección:
```

## Ejercicio 1: GET orden ajena

### Contexto

Alice consulta una orden propia y luego cambia el ID.

### Request

`GET /api/orders/11` con `aliceToken`.

### Resultado observado

Registrar código HTTP y `ownerId`.

### Preguntas

1. ¿Qué está ocurriendo?
2. ¿Cuál es el activo?
3. ¿Quién es el sujeto?
4. ¿Cuál es el objeto?
5. ¿Qué autorización debería existir?
6. ¿Cuál es el impacto?
7. ¿Cómo lo corregirías?
8. ¿Cómo comprobarías que realmente quedó corregido?

## Ejercicio 2: PUT sobre orden ajena

### Request

`PUT /api/orders/11/shipping-address` con `aliceToken`.

### Preguntas

1. ¿La petición está autenticada?
2. ¿Alice está autorizada sobre la orden 11?
3. ¿Qué comprobación falta?
4. ¿Dónde debería implementarse?
5. ¿Es suficiente ocultar el botón en el frontend?

## Ejercicio 3: DELETE sobre orden ajena

### Request

`DELETE /api/orders/13` con `aliceToken`.

### Preguntas

Identifica activo, sujeto, acción, objeto, regla faltante, impacto y mitigación.

## Ejercicio 4: Documentos privados

### Request

`GET /api/documents/502` con `aliceToken`.

### Preguntas

¿El patrón se parece al de órdenes? ¿Dónde debería verificarse la propiedad?

## Ejercicio 5: Múltiples identificadores

### Request

`GET /api/users/1001/orders/11` con `aliceToken`.

### Preguntas

1. ¿Cuál valor proviene del JWT?
2. ¿Cuáles valores fueron enviados por el cliente?
3. ¿Qué relación debe verificar el servidor?

## Ejercicio 6: BFLA

### Request

`DELETE /api/admin/users/1002` con `aliceToken`.

### Preguntas

¿Es BOLA o BFLA? ¿Qué control de rol debería existir?

## Ejercicio 7: Exposición de propiedades

### Request

`GET /api/profile/1001` con `aliceToken`.

### Pregunta

¿El hecho de estar autorizado para consultar un perfil significa que deben devolverse todas sus propiedades?

## Ejercicio 8: Confianza en datos del cliente

### Request

`GET /api/orders/11/client-trust?userId=1002` con `aliceToken`.

### Preguntas

1. ¿Qué usuario viene autenticado por el JWT?
2. ¿Qué dato de identidad fue enviado por el cliente?
3. ¿Por qué ese `userId` no debe decidir autorización?
4. ¿Qué debería usar el backend como fuente confiable de identidad?
5. ¿Cómo verificarías la corrección usando una ruta segura?
