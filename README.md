# Sistema de Matrícula Académica - Microservicios

Plataforma de gestión de matrículas universitarias construida con una arquitectura de microservicios. Permite administrar alumnos, cursos, categorías académicas, descuentos y procesar matrículas con sus comprobantes de pago.

El sistema separa la información académica (alumnos y cursos) del proceso transaccional de matrícula, comunicando ambos servicios de forma segura mediante tokens JWT.

## Arquitectura

```
                       ┌──────────────┐
                       │   Keycloak   │
                       │  (port 8080) │
                       └──────▲───────┘
                              │ valida JWT
                              │
   ┌─────────────────┐  Feign  ┌──────────────────┐
   │   ms-matricula  │────────▶│ ms-curso-alumno  │
   │   (port 8082)   │         │   (port 8081)    │
   └────────┬────────┘         └────────┬─────────┘
            │                           │
            ▼                           ▼
        ┌────────────────────────────────────┐
        │       PostgreSQL (port 5432)       │
        │              db: test              │
        └────────────────────────────────────┘
```

## Microservicios

### ms-curso-alumno (puerto 8081)

Servicio responsable del catálogo académico. Administra la información de los alumnos, los cursos ofertados y las categorías que agrupan a los cursos.

- **Alumno** ↔ **PerfilAlumno** (relación 1 a 1): cada alumno tiene un perfil con dirección, teléfono, fecha de nacimiento y carrera.
- **Curso** ↔ **Categoria** (relación muchos a muchos): un curso puede pertenecer a varias categorías y una categoría agrupa múltiples cursos.

### ms-matricula (puerto 8082)

Servicio responsable del proceso de matrícula. Registra cada matrícula con su comprobante, los cursos seleccionados y los descuentos aplicados. Antes de registrar una matrícula, consulta al servicio `ms-curso-alumno` para validar que el alumno y los cursos existan.

- **Matricula** ↔ **Comprobante** (relación 1 a 1): cada matrícula genera un comprobante con número, monto, método de pago y observación.
- **Matricula** ↔ **Descuento** (relación muchos a muchos): se pueden aplicar varios descuentos a una matrícula.
- **Matricula** referencia los cursos y al alumno por id, datos que se obtienen del otro microservicio mediante Feign.

## Stack tecnológico

- Java 21
- Spring Boot 3.3.4
- Spring Cloud 2023.0.3 (OpenFeign)
- Spring Security + OAuth2 Resource Server
- Spring Data JPA / Hibernate
- PostgreSQL 16
- Keycloak 24+
- Maven
- Lombok

## Endpoints

### ms-curso-alumno

| Método | Ruta | Roles |
|--------|------|-------|
| GET | `/api/v1/alumnos` | USER, ADMIN |
| GET | `/api/v1/alumnos/{id}` | USER, ADMIN |
| POST | `/api/v1/alumnos` | ADMIN |
| PUT | `/api/v1/alumnos/{id}` | ADMIN |
| DELETE | `/api/v1/alumnos/{id}` | ADMIN |
| GET | `/api/v1/cursos` | USER, ADMIN |
| GET | `/api/v1/cursos/{id}` | USER, ADMIN |
| POST | `/api/v1/cursos` | ADMIN |
| PUT | `/api/v1/cursos/{id}` | ADMIN |
| DELETE | `/api/v1/cursos/{id}` | ADMIN |
| GET | `/api/v1/categorias` | USER, ADMIN |
| POST | `/api/v1/categorias` | ADMIN |
| PUT | `/api/v1/categorias/{id}` | ADMIN |
| DELETE | `/api/v1/categorias/{id}` | ADMIN |

### ms-matricula

| Método | Ruta | Roles |
|--------|------|-------|
| GET | `/api/v1/matriculas` | USER, ADMIN |
| GET | `/api/v1/matriculas/{id}` | USER, ADMIN |
| POST | `/api/v1/matriculas` | ADMIN |
| PUT | `/api/v1/matriculas/{id}` | ADMIN |
| DELETE | `/api/v1/matriculas/{id}` | ADMIN |
| GET | `/api/v1/descuentos` | USER, ADMIN |
| POST | `/api/v1/descuentos` | ADMIN |
| PUT | `/api/v1/descuentos/{id}` | ADMIN |
| DELETE | `/api/v1/descuentos/{id}` | ADMIN |

## Requisitos previos

- JDK 21
- Maven 3.8+
- PostgreSQL 16
- Keycloak 24+

## Configuración

### PostgreSQL

Crear la base de datos y el usuario:

```sql
CREATE USER admin WITH PASSWORD 'admin123' SUPERUSER;
CREATE DATABASE test OWNER admin;
```

### Keycloak

1. Levantar Keycloak en el puerto 8080
2. Importar el realm `spring-realm`
3. Verificar que estén configurados:
   - Realm: `spring-realm`
   - Client: `spring-client` (secret: `spring-client-secret`)
   - Roles: `USER`, `ADMIN`
   - Usuarios de prueba:
     - `usuario` / `123456` (USER, ADMIN)
     - `nuevousuario` / `123abc` (USER, ADMIN)

## Cómo ejecutar

### 1. Iniciar ms-curso-alumno

```bash
cd ms-curso-alumno
mvn spring-boot:run
```

### 2. Iniciar ms-matricula

```bash
cd ms-matricula
mvn spring-boot:run
```

> El orden es importante: `ms-matricula` consume a `ms-curso-alumno` mediante Feign, así que el segundo debe estar arriba primero.

## Pruebas con Postman

1. Importar la colección `postman-collection.json`
2. Ejecutar el request **"Login usuario"** para obtener el token JWT (se guarda automáticamente en una variable de colección)
3. Flujo recomendado:
   - Crear categoría → crear curso → crear alumno
   - Crear descuento
   - Crear matrícula (valida alumno y cursos vía Feign)
   - Obtener matrícula (enriquece la respuesta con datos del otro microservicio)

### Obtener token manualmente

```bash
curl -X POST http://localhost:8080/realms/spring-realm/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=spring-client" \
  -d "client_secret=spring-client-secret" \
  -d "username=usuario" \
  -d "password=123456"
```

## Características técnicas

- **API REST** con nomenclatura en plural y versionado en la URL (`/api/v1/...`)
- **Status codes** consistentes (200, 201, 204, 400, 401, 403, 404, 409, 500)
- **ORM** con Spring Data JPA y mapeo de relaciones 1 a 1 y muchos a muchos
- **Autorización por roles** con Spring Security
- **Validación de JWT** mediante OAuth2 Resource Server con Keycloak como Identity Provider
- **Comunicación inter-servicios** con OpenFeign y propagación automática del token JWT
- **Manejo centralizado de errores** con `@RestControllerAdvice`
- **Validación de entrada** con Bean Validation (`@Valid`, `@NotBlank`, `@Email`)

## Estructura del proyecto

```
.
├── ms-curso-alumno/
│   ├── src/main/java/com/examen/cursoalumno/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   └── service/
│   └── src/main/resources/application.properties
├── ms-matricula/
│   ├── src/main/java/com/examen/matricula/
│   │   ├── client/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   └── service/
│   └── src/main/resources/application.properties
└── postman-collection.json
```
