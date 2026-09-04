# Evaluacion final practica: SecureDocs intencionalmente vulnerable

Esta guia orienta la evaluacion final practica del curso sobre la rama `evaluacion-final`. La aplicacion contiene vulnerabilidades intencionales para un entorno controlado de aprendizaje; no representa una configuracion apta para produccion.

## Ruta rapida

1. Levanta SecureDocs desde `Modulo 10/securedocs-devsecops`.
2. Crea o usa dos usuarios `USER` y un usuario `ADMIN`.
3. Sube documentos con usuarios distintos.
4. Reproduce cada comportamiento vulnerable de la tabla.
5. Corrige el codigo en los archivos indicados sin romper upload, cifrado ni autenticacion JWT.
6. Ejecuta `mvn test` y entrega evidencias breves.

## Mapa de trabajo

| Tema | Archivo principal | Que revisar |
|---|---|---|
| BOLA | `src/main/java/com/securedocs/document/DocumentService.java` | Busquedas de documento por `documentId` sin validar `ownerId`. |
| BOLA | `src/main/java/com/securedocs/document/DocumentController.java` | Rutas `GET /api/documents/{documentId}`, download y delete. |
| BFLA | `src/main/java/com/securedocs/document/AdminDocumentController.java` | Uso de `@PreAuthorize` en endpoints administrativos. |
| Identidad controlada por cliente | `src/main/java/com/securedocs/document/DocumentController.java` | Ruta `GET /api/documents/users/{ownerId}`. |
| Metadata sensible | `src/main/java/com/securedocs/document/dto/DocumentResponse.java` y `DocumentMapper.java` | Campos `bucketName` y `objectKey` expuestos al cliente. |
| Rate limiting | `src/main/java/com/securedocs/security/AuthenticationService.java` | Login sin throttling, lockout ni respuesta `429`. |
| Replay/idempotencia | `src/main/java/com/securedocs/document/DocumentController.java` y `DocumentService.java` | Ruta `POST /api/documents/{documentId}/share` sin `Idempotency-Key`. |
| Secretos e infraestructura | `compose.yml` y archivos de configuracion | Secretos visibles de laboratorio, Vault dev y variables de entorno. |
| Cifrado en reposo | `src/main/java/com/securedocs/crypto/**` y `DocumentService.java` | Mantener AES-256-GCM antes de almacenar en RustFS. |
| Logs y trazabilidad | Filtros/configuracion de logging y logs de servicios | Revisar `correlationId`, eventos y datos que no deberian registrarse. |

## Vulnerabilidades a encontrar y corregir

| Vulnerabilidad | Comportamiento vulnerable esperado | Concepto de correccion | No romper |
|---|---|---|---|
| BOLA | Un usuario autenticado puede consultar, descargar o eliminar un documento activo de otro usuario si conoce el `documentId`. | Autorizar con recurso y sujeto: buscar por `documentId + ownerId + ACTIVE` o validar ownership antes de devolver el recurso. | Descarga y descifrado existentes. |
| BFLA | Un usuario `USER` puede invocar `/api/admin/documents`. | Restringir funciones administrativas a `ADMIN` con autorizacion a nivel metodo/ruta. | Acceso legitimo del admin. |
| JWT != autorizacion | Tener un JWT valido permite entrar a rutas que igual deberian validar permisos y ownership. | Separar autenticacion de autorizacion: token valido no alcanza para recursos ajenos o funciones admin. | Login y formato Bearer. |
| Identidad controlada por cliente | `GET /api/documents/users/{ownerId}` lista documentos de cualquier `ownerId` enviado por URL. | Derivar identidad desde `@AuthenticationPrincipal`; no confiar en IDs enviados por el cliente para decidir propietario. | Listado normal de documentos propios. |
| Metadata sensible | La respuesta de documentos expone `bucketName` y `objectKey`. | Usar DTOs publicos que oculten detalles internos de storage. | Campos funcionales para el usuario. |
| Rate limiting | Login acepta intentos repetidos sin throttling ni bloqueo. | Agregar limite por usuario/IP, errores graduales y respuesta `429` cuando aplique. | Validacion de credenciales correcta. |
| Replay/idempotencia | `POST /api/documents/{documentId}/share` acepta solicitudes repetidas sin clave de idempotencia. | Exigir `Idempotency-Key`, persistir resultado por operacion y evitar efectos duplicados. | Contrato HTTP claro. |

## Pruebas sugeridas

| Caso | Como probar | Resultado vulnerable esperado | Resultado corregido esperado |
|---|---|---|---|
| BOLA detalle | Login con usuario A, obtener `documentId` de usuario B y llamar `GET /api/documents/{id}`. | `200 OK` con metadata del documento B. | `404 Not Found` o `403 Forbidden` segun la decision de diseno. |
| BOLA descarga | Repetir con `GET /api/documents/{id}/download`. | Descarga exitosa del archivo ajeno. | Bloqueo sin revelar el recurso. |
| BOLA delete | Repetir con `DELETE /api/documents/{id}`. | Documento ajeno eliminado o marcado `DELETED`. | Operacion rechazada. |
| BFLA | Login como `USER` y llamar `GET /api/admin/documents`. | `200 OK`. | `403 Forbidden`. |
| Identidad | Login como usuario A y llamar `GET /api/documents/users/{idUsuarioB}`. | Lista documentos de B. | Lista solo documentos de A o rechaza la ruta. |
| Metadata | Consultar cualquier documento. | Respuesta incluye `bucketName` y `objectKey`. | Esos campos no aparecen en la API publica. |
| Rate limiting | Enviar varios logins fallidos seguidos. | No aparece `429 Too Many Requests`. | Tras el umbral aparece `429`. |
| Replay | Repetir dos veces el `POST /api/documents/{id}/share?targetEmail=test@example.com`. | Ambas solicitudes se aceptan como nuevas. | La segunda reutiliza respuesta o se rechaza por falta/duplicado de idempotencia. |

## Checklist de entrega

- [ ] Evidencia de reproduccion de cada vulnerabilidad antes de corregirla.
- [ ] Explicacion corta de por que JWT no reemplaza autorizacion por recurso.
- [ ] Cambios de codigo en los archivos indicados.
- [ ] Evidencia de `mvn test` exitoso.
- [ ] Resumen de codigos HTTP usados: `401`, `403`, `404` y `429` cuando corresponda.
- [ ] Nota sobre secretos de laboratorio: Docker/Vault usan valores visibles solo para esta practica.
- [ ] Confirmacion de que upload validation y cifrado en reposo siguen funcionando.

## Pistas sin solucion completa

- Busca los marcadores `TODO-EVAL-BOLA`, `TODO-EVAL-BFLA`, `TODO-EVAL-IDENTITY`, `TODO-EVAL-METADATA`, `TODO-EVAL-RATE-LIMIT` y `TODO-EVAL-REPLAY`.
- Si una ruta recibe `ownerId` desde URL, preguntate si ese dato deberia venir del usuario autenticado.
- Si una respuesta expone nombres internos de storage, preguntate si el cliente necesita conocerlos.
- Si una accion cambia estado o dispara efectos externos, preguntate que pasa cuando el cliente reintenta por timeout.
- Si un endpoint devuelve `401`, `403` o `404`, justifica la decision: no son codigos intercambiables.

## Temas conectados del curso

| Tema | Pregunta guia |
|---|---|
| BOLA | El recurso pertenece realmente al sujeto autenticado? |
| BFLA | El rol tiene permiso para ejecutar esta funcion? |
| JWT != autorizacion | El token prueba identidad, pero que valida permisos? |
| Input validation | Que validaciones de archivo deben mantenerse? |
| Rate limiting | Como se limita fuerza bruta o abuso automatizado? |
| Replay/idempotencia | Que pasa si la misma operacion llega dos veces? |
| Secretos/env/Docker/Vault | Que valores son de laboratorio y cuales serian inaceptables en produccion? |
| Encryption at rest | Donde se cifra antes de persistir? |
| Logs/correlationId | Hay trazabilidad sin filtrar datos sensibles? |
| HTTP 401/403/404/429 | Que revela o protege cada codigo? |
