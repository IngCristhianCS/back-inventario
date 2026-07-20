# Módulo de Inventario de Activos Tecnológicos — Backend

Solución backend (Spring Boot 3 / Java 21) para la administración y control de activos
tecnológicos institucionales. Expone una API REST segura con JWT, generación automática
de folios, filtros dinámicos, validación de transiciones de estado y generación de reportes
ZIP (Excel + auditoría) en Base64.

## 1. Stack tecnológico

| Componente        | Tecnología                          |
|-------------------|-------------------------------------|
| Lenguaje          | Java 21                             |
| Framework         | Spring Boot 3.3.x                   |
| Build             | Maven                               |
| Persistencia      | Spring Data JPA (Hibernate)         |
| Base de datos     | MariaDB (prod) / H2 (dev, en memoria) |
| Seguridad         | Spring Security + JWT (jjwt)        |
| Reportes Excel    | Apache POI                          |
| Documentación API | springdoc-openapi (Swagger UI)      |

## 2. Arquitectura por capas

```
controller  ->  service  ->  repository  ->  base de datos
     |             |
    dto        domain (entidades)
   mapper      spec (Criteria filtros)
```

- **controller**: endpoints REST, validación de entrada y autorización por rol.
- **service**: lógica de negocio (folios, transiciones de estado, reportes).
- **repository**: acceso a datos con Spring Data JPA + `JpaSpecificationExecutor`.
- **dto**: objetos de transferencia (separados de las entidades).
- **security**: filtro JWT, configuración y manejo de errores 401/403.
- **exception**: manejo centralizado con formato de error uniforme.

## 3. Modelo de datos

- **categories** (catálogo maestro): `id`, `name`, `prefix_code` (3 caracteres, único).
- **assets** (transaccional): `id` (UUID), `inventory_folio`, `serial_number` (único),
  `brand_model`, `status`, `acquisition_cost`, `created_at`, `category_id` (FK).
- **users**: `id`, `username` (único), `password` (BCrypt), `role` (ADMIN/USER).

### Folio de inventario

Formato `[PREFIJO]-[AÑO]-[CONSECUTIVO]`, ej. `LAP-2026-001`. El prefijo se obtiene de la
categoría; el consecutivo se calcula por prefijo y año en curso.

### Estados y transiciones

Estados: `DISPONIBLE`, `ASIGNADO`, `EN_MANTENIMIENTO`, `BAJA`.
`BAJA` es un estado terminal: no puede transicionar a ningún estado operativo.
La validación se implementa en la capa de negocio (`AssetStateTransitionValidator`).

## 4. Cómo ejecutar

### Requisitos

- JDK 21 (`java -version` debe mostrar 21).
- Maven 3.9+ (o usar el wrapper `./mvnw` si se genera).

### Opción A — Perfil `dev` (H2 en memoria, sin instalar nada)

```powershell
cd backend
mvn spring-boot:run
# o especificando el perfil explicitamente:
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
```

- La base H2 se crea y puebla automáticamente al arrancar.
- Consola H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:inventorydb`, user `sa`).

### Opción B — Perfil `prod`

1. Crear la base de datos y tablas:
   ```powershell
   mysql -u root -p < db/schema.sql
   ```
2. Ajustar credenciales por variables de entorno (o usar los valores por defecto):
   ```powershell
   $env:SPRING_PROFILES_ACTIVE="prod"
   $env:DB_URL="jdbc:mariadb://localhost:3306/inventory_db"
   $env:DB_USER="inventory"
   $env:DB_PASSWORD="inventory"
   mvn spring-boot:run
   ```

Los usuarios de prueba se crean automáticamente al iniciar (ver más abajo).

## 5. Usuarios de prueba

| Usuario | Contraseña | Rol   | Permisos                                             |
|---------|------------|-------|------------------------------------------------------|
| admin   | admin123   | ADMIN | Consultar, registrar, actualizar, cambiar estado, baja, exportar |
| user    | user123    | USER  | Consultar y exportar reportes                        |

## 6. Documentación de la API

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## 7. Endpoints principales

| Método | Ruta                        | Rol      | Descripción                                  |
|--------|-----------------------------|----------|----------------------------------------------|
| POST   | `/api/auth/login`           | Público  | Autenticación, devuelve JWT                  |
| GET    | `/api/categories`           | Autenticado | Lista categorías                          |
| POST   | `/api/categories`           | ADMIN    | Crea categoría                               |
| GET    | `/api/assets`               | Autenticado | Busca activos (filtros, paginación, orden) |
| GET    | `/api/assets/{id}`          | Autenticado | Detalle de activo                         |
| POST   | `/api/assets`               | ADMIN    | Registra activo (genera folio)               |
| PUT    | `/api/assets/{id}`          | ADMIN    | Actualiza activo                             |
| PATCH  | `/api/assets/{id}/status`   | ADMIN    | Cambia estado (valida transición)            |
| GET    | `/api/assets/report`        | Autenticado | Genera reporte ZIP en Base64              |

### Parámetros de búsqueda (`GET /api/assets`)

`serialNumber`, `brandModel`, `categoryId`, `status`, `minCost`, `maxCost`,
`page`, `size`, `sort` (ej. `sort=acquisitionCost,desc`).

## 8. Ejemplos rápidos (cURL)

```bash
# 1) Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 2) Crear activo (usar el token del paso anterior)
curl -X POST http://localhost:8080/api/assets \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"serialNumber":"SN-001","brandModel":"Dell Latitude 5540","acquisitionCost":18500.00,"categoryId":1}'

# 3) Buscar con filtros y paginación
curl "http://localhost:8080/api/assets?status=DISPONIBLE&page=0&size=10&sort=createdAt,desc" \
  -H "Authorization: Bearer <TOKEN>"

# 4) Reporte ZIP en Base64
curl "http://localhost:8080/api/assets/report?status=DISPONIBLE" \
  -H "Authorization: Bearer <TOKEN>"
```

## 9. Seguridad

- Autenticación stateless con JWT firmado (HMAC-SHA). El token viaja en el header
  `Authorization: Bearer <token>`.
- La clave secreta se inyecta por la variable de entorno `JWT_SECRET` (Base64).
  El valor por defecto es solo para desarrollo; **cámbielo en producción**.
- Autorización por rol declarada con `@PreAuthorize` en los controladores.

## 10. Formato de error uniforme

```json
{
  "timestamp": "2026-05-26T18:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "El número de serie es obligatorio",
  "path": "/api/assets",
  "errors": [
    { "field": "serialNumber", "message": "El número de serie es obligatorio" }
  ]
}
```

## 11. Estructura del proyecto

```
backend/
├── db/schema.sql                 # Script MariaDB (tablas, índices, datos)
├── postman/                      # Colección Postman
├── pom.xml
└── src/main/java/com/softtek/inventory/
    ├── config/                   # OpenAPI, beans, seeder de datos
    ├── controller/               # Endpoints REST
    ├── domain/                   # Entidades JPA y enums
    ├── dto/                      # Requests y responses
    ├── exception/                # Excepciones + handler global
    ├── mapper/                   # Entidad <-> DTO
    ├── repository/               # Spring Data JPA
    ├── security/                 # JWT, filtros, config de seguridad
    ├── service/                  # Lógica de negocio
    └── spec/                     # Specifications (filtros dinámicos)
```

## 12. Colección Postman

Importar `postman/Inventario-Activos.postman_collection.json`. Incluye la variable
`baseUrl` y guarda automáticamente el token tras el login.
