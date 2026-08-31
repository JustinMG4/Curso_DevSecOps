# Guía de laboratorio SecureDocs

Esta guía permite ejecutar la demostración del Módulo 10 sin reconstruir el proyecto desde cero.

## Paso 1: Levantar el stack

## Qué mostrar

Ejecutar desde `Modulo 10/securedocs-devsecops`:

```bash
docker compose up --build
```

## Qué preguntar

¿Qué servicios deberían ser accesibles desde el host y cuáles deberían quedar solo en la red interna?

## Resultado esperado

La API responde en `http://localhost:8080/actuator/health`. PostgreSQL, RustFS y Vault se comunican con la API por red Docker.

## Paso 2: Revisar secretos de laboratorio

## Qué mostrar

Abrir `compose.yml` y ubicar el servicio `vault`.

## Vulnerabilidad

Vault dev usa token raíz y secretos conocidos. Esto es aceptable solo para laboratorio porque facilita el arranque reproducible.

## Archivo

`compose.yml`

## Corrección conceptual

En un entorno real, Vault debe usar storage persistente, políticas, tokens de corta vida, autenticación de workload y rotación.

## Resultado esperado

Los estudiantes distinguen bootstrap de laboratorio frente a gestión de secretos real.

## Paso 3: Autenticación

## Qué mostrar

Ejecutar login:

```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"usera","password":"UserA123!"}'
```

## Archivo

`src/main/java/com/securedocs/security/AuthenticationService.java`

## Corrección

El login usa `AuthenticationManager`; no compara contraseñas manualmente.

## Resultado esperado

Se obtiene un JWT. El password nunca aparece en logs ni respuestas.

## Paso 4: Subir documento cifrado

## Qué mostrar

Subir un PDF, PNG o JPG:

```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Authorization: Bearer <TOKEN_USER_A>" \
  -F "file=@documento.pdf;type=application/pdf"
```

## Archivo

`src/main/java/com/securedocs/document/DocumentService.java`

## Vulnerabilidad que se evita

El archivo no se guarda en PostgreSQL ni se sube plano a RustFS.

## Resultado esperado

La respuesta incluye `id`, `checksumSha256`, `encryptionAlgorithm` y metadata. No devuelve `objectKey`, credenciales ni llaves.

## Paso 5: BOLA controlado

## Qué mostrar

1. Autenticar `usera` y subir un archivo.
2. Autenticar `userb`.
3. Intentar consultar el documento de `usera` usando el token de `userb`.

```bash
curl -i http://localhost:8080/api/documents/<DOCUMENT_ID_USER_A> \
  -H "Authorization: Bearer <TOKEN_USER_B>"
```

## Archivo

`src/main/java/com/securedocs/document/repository/DocumentRepository.java`

## Corrección

El repositorio consulta con `findByIdAndOwnerIdAndStatus`.

## Resultado esperado

La API responde `404`, no `403`, para no confirmar si el documento existe.

## Paso 6: Descargar documento

## Qué mostrar

```bash
curl -L http://localhost:8080/api/documents/<DOCUMENT_ID>/download \
  -H "Authorization: Bearer <TOKEN_USER_A>" \
  -o descargado.pdf
```

## Archivo

`src/main/java/com/securedocs/crypto/CryptoService.java`

## Resultado esperado

El usuario recibe el archivo descifrado. RustFS conserva el payload cifrado con versión, IV único y ciphertext autenticado.

## Paso 7: Administración

## Qué mostrar

Autenticar `admin` y listar documentos:

```bash
curl http://localhost:8080/api/admin/documents \
  -H "Authorization: Bearer <TOKEN_ADMIN>"
```

## Archivo

`src/main/java/com/securedocs/document/AdminDocumentController.java`

## Resultado esperado

Solo usuarios con `ROLE_ADMIN` pueden acceder.

## Preguntas posibles

- ¿Por qué UUID no soluciona BOLA por sí mismo?
- ¿Por qué BCrypt no necesita un salt manual externo?
- ¿Por qué no guardar URLs físicas de RustFS en PostgreSQL?
- ¿Qué cambia al pasar de Vault dev a Vault productivo?
- ¿Por qué AES-GCM requiere IV único por operación?
