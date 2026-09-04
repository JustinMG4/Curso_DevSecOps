# SecureDocs DevSecOps Lab

SecureDocs es una aplicación Spring Boot para el Módulo 10. Permite registrar usuarios, autenticarse con JWT y administrar documentos cifrados antes de almacenarlos en RustFS mediante API S3 compatible.

> Rama `evaluacion-final`: esta variante contiene vulnerabilidades intencionales para la evaluación final práctica. Ver `docs/FINAL_EVALUATION_STUDENT_GUIDE.md`.

## Ruta rápida

1. Entrar al proyecto:
   ```bash
   cd "Modulo 10/securedocs-devsecops"
   ```
2. Levantar el laboratorio completo:
   ```bash
   docker compose up --build
   ```
3. Probar salud de la API:
   ```bash
   curl http://localhost:8080/actuator/health
   ```

## Servicios

| Servicio | Contenedor | Uso | Acceso desde host |
|---|---|---|---|
| SecureDocs API | `securedocs-api` | REST API Spring Boot | `http://localhost:8080` |
| PostgreSQL | `securedocs-postgres` | Metadata y usuarios | `localhost:55432` para diagnóstico |
| RustFS | `securedocs-rustfs` | Object storage S3 compatible | Red interna Docker |
| Vault | `securedocs-vault` | Secretos de laboratorio | Red interna Docker |

## Credenciales de laboratorio

Estos valores son deliberadamente de laboratorio y se cargan en Vault dev al iniciar el contenedor. No son secretos reales ni deben copiarse a producción.

| Usuario | Password | Rol |
|---|---|---|
| `usera` | `UserA123!` | `USER` |
| `userb` | `UserB123!` | `USER` |
| `admin` | `Admin123!` | `ADMIN` |

## Endpoints principales

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/register` | Registra usuario `USER` |
| POST | `/api/auth/login` | Emite JWT |
| POST | `/api/documents` | Sube archivo `multipart/form-data` con campo `file` |
| GET | `/api/documents` | Lista documentos propios |
| GET | `/api/documents/{id}` | Consulta metadata propia |
| GET | `/api/documents/{id}/download` | Descarga y descifra documento propio |
| DELETE | `/api/documents/{id}` | Elimina objeto y marca metadata como `DELETED` |
| GET | `/api/admin/documents` | Lista documentos activos como admin |

## Ejemplo mínimo

```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"usera","password":"UserA123!"}'
```

Subida:

```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Authorization: Bearer <TOKEN>" \
  -F "file=@documento.pdf;type=application/pdf"
```

## Decisiones de alcance

| Tema | Decisión para mañana |
|---|---|
| Vault | Modo dev con bootstrap automático de secretos de laboratorio. |
| PostgreSQL | Flyway crea solo `users` y `documents`. |
| Cifrado | AES-256-GCM antes de subir a RustFS. El payload almacena versión, IV y ciphertext. |
| Ownership | En la rama `evaluacion-final` hay fallas intencionales de BOLA/BFLA para que el estudiante las encuentre y corrija. |
| Docker | La API se expone en `8080`; PostgreSQL usa `55432` solo para diagnóstico y evita conflicto con host `5432`. |

## Verificación local

```bash
mvn test
mvn -DskipTests package
docker compose config
```

## Limitaciones conocidas

- Vault dev no es persistente ni seguro para producción.
- La contraseña de PostgreSQL se pasa también por variable de entorno de bootstrap porque el datasource de Spring debe existir antes de inicializar el cliente Vault.
- RustFS depende de la imagen pública `rustfs/rustfs:latest`; si el entorno del servidor no puede descargarla, validar previamente el nombre/tag disponible.
