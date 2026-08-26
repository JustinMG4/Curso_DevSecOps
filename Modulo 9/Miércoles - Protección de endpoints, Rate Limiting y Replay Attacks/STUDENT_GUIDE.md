# Guia del estudiante

## Ejercicio 1 - Rate Limiting

Obtenga un JWT y envie 6 intentos de login consecutivos contra la version vulnerable.

Preguntas:

- Que riesgo aparece si un atacante puede probar credenciales sin limite?
- Que codigo HTTP esperaria despues de implementar el control?
- Por que el limite de login puede depender de la IP?

## Ejercicio 2 - Throttling

Ejecute 10 solicitudes concurrentes a `POST /api/reports/account-statement`.

Preguntas:

- Que recurso estamos protegiendo?
- Por que un rate limit no garantiza que solo existan 3 reportes simultaneos?
- Que deberia observar en los logs?

## Ejercicio 3 - Replay en transferencias

Realice dos veces la misma transferencia usando la misma `Idempotency-Key` contra la version vulnerable.

Preguntas:

- Por que autenticacion y autorizacion no resuelven este problema?
- Que dato necesita recordar el servidor?
- Que deberia ocurrir si la misma key llega con otro body?

## Ejercicio 4 - OTP single-use

Solicite un OTP y utilicelo dos veces para restablecer password.

Preguntas:

- Por que el OTP puede seguir siendo matematicamente correcto pero no deberia aceptarse?
- Que diferencia hay entre expirar y consumir?

## Ejercicio 5 - Nonce + Timestamp

Confirme dos veces el mismo beneficiario con los mismos headers `X-Nonce` y `X-Timestamp`.

Preguntas:

- Que protege el timestamp?
- Que protege el nonce?
- Por que ambos controles deben validarse juntos?

No busque primero la solucion. Reproduzca, explique con sus palabras y recien despues implemente.
