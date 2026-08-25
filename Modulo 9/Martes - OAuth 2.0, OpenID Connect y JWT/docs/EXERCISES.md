# Ejercicios

## Práctica guiada

### TODO-TUE-01 - Audience

Archivo: `student-starter/src/main/java/com/example/secureorders/security/JwtValidationConfig.java`.

Problema inicial: un JWT firmado, vigente y con issuer correcto puede ser aceptado aunque su `aud` sea incorrecto.

Resultado esperado: `wrong-audience` debe producir `401`.

### TODO-TUE-02 - Scope de lectura

Archivo: `student-starter/src/main/java/com/example/secureorders/controller/OrderController.java`.

Problema inicial: un JWT válido sin `orders.read` puede consultar pedidos.

Resultado esperado: falta de `orders.read` debe producir `403`.

### TODO-TUE-03 - Validación DTO

Archivo: `student-starter/src/main/java/com/example/secureorders/dto/CreateOrderRequest.java`.

Problema inicial: `quantity = -5` puede ser aceptado.

Resultado esperado: cantidad negativa debe producir `400`.

### TODO-TUE-04 - Scope de escritura

Archivo: `student-starter/src/main/java/com/example/secureorders/controller/OrderController.java`.

Problema inicial: un JWT válido sin `orders.write` puede crear pedidos.

Resultado esperado: falta de `orders.write` debe producir `403`.

## Práctica aplicada: cancelar pedido

Implementar `POST /api/orders/{id}/cancel`.

Objetivos:

- El Controller delega en `OrderService`.
- El Service busca el pedido mediante `OrderRepository`.
- Si no existe, lanza `OrderNotFoundException`.
- Si existe, cambia estado a `CANCELLED`, guarda y devuelve DTO.
- El endpoint requiere `SCOPE_orders.cancel`.

Matriz a completar:

| Caso | Token | Operación | Resultado obtenido | ¿Por qué? |
|---|---|---|---|---|
| A | Sin token | GET pedidos |  |  |
| B | read | GET pedidos |  |  |
| C | read | POST pedido |  |  |
| D | write | POST pedido |  |  |
| E | read | Cancelar |  |  |
| F | cancel | Cancelar |  |  |
