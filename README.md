# Paseo App — Backend (EntregableCesde)

API REST en Spring Boot para la gestión de usuarios, espacios comunes y reservas de una unidad residencial. Consumida por el frontend en [`../paseoappfront`](../paseoappfront).

**Integrantes:** Ana Sofía Muñoz · Jose Jesus Vargas

## Stack

- Java 17, Spring Boot 4.0.3 (Spring MVC, Spring Data JPA, Spring Security)
- PostgreSQL
- JWT (`io.jsonwebtoken` / jjwt) para autenticación sin estado
- Maven (con wrapper `mvnw` / `mvnw.cmd`, no necesitas tener Maven instalado)

## Estructura del código

```
src/main/java/com/example/JoseAppCesde/
├── Application.java
├── config/          CORS, Spring Security (JWT) y beans de seguridad (BCrypt)
├── controllers/     Controladores REST (Usuario, Espacio, Reserva, Auth)
├── dto/             Objetos de transferencia (nunca se expone la entidad ni el password)
├── exception/       Excepciones de negocio + manejador global (respuestas JSON consistentes)
├── models/          Entidades JPA: Usuario, Espacio, Reserva
├── repository/      Repositorios Spring Data JPA
├── security/        JwtService (firma/valida tokens) y JwtAuthenticationFilter
└── services/        Lógica de negocio y reglas de validación
```

## Requisitos previos

- JDK 17+
- PostgreSQL corriendo localmente (o accesible por red)
- Una base de datos creada (por defecto se llama `events`):
  ```sql
  CREATE DATABASE events;
  ```

## Configuración (`src/main/resources/application.properties`)

Todos los valores tienen un default para desarrollo local, pero se sobrescriben con variables de entorno al desplegar — así el mismo `.jar` sirve para local y para producción sin tocar código:

| Variable de entorno | Default local | Descripción |
|---|---|---|
| `PORT` | `8080` | Puerto HTTP del backend |
| `DB_URL` | `jdbc:postgresql://localhost:5432/events` | Cadena de conexión JDBC |
| `DB_USERNAME` | `postgres` | Usuario de PostgreSQL |
| `DB_PASSWORD` | `changeme-local` | Contraseña de PostgreSQL |
| `DDL_AUTO` | `update` | Estrategia de Hibernate (`update` conserva datos; usa `create` solo para recrear el esquema desde cero) |
| `SHOW_SQL` | `true` | Loguea el SQL generado por Hibernate |
| `APP_CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Orígenes permitidos (separados por coma) para el frontend |
| `JWT_SECRET` | clave de ejemplo incluida | **Cámbiala en producción** por una cadena aleatoria de al menos 32 caracteres |
| `JWT_EXPIRATION_MINUTES` | `120` | Minutos de validez del token |

### Secretos locales (sin exportar variables de entorno a mano)

Para no tener que exportar variables cada vez que abres una terminal, puedes crear un archivo `src/main/resources/application-local.properties` (está en `.gitignore`, **nunca se sube**) con tus valores reales:

```bash
cd src/main/resources
cp application-local.properties.example application-local.properties
# edita application-local.properties con tu contraseña real de Postgres
```

Spring Boot lo carga automáticamente (`spring.config.import=optional:application-local.properties` en `application.properties`) y sus valores pisan los defaults. Si no lo creas, simplemente se usan los defaults de la tabla anterior o las variables de entorno del sistema.

## Cómo correrlo

```bash
./mvnw spring-boot:run
```

(en Windows: `mvnw.cmd spring-boot:run`). Al primer arranque, Hibernate crea las tablas `usuarios`, `espacios` y `reservas` automáticamente.

Para compilar sin correr:

```bash
./mvnw compile
```

## Autenticación (JWT)

- `POST /api/usuarios` (registro) y `POST /api/auth/login` son públicos y devuelven:
  ```json
  { "token": "...", "usuario": { "id", "nombre", "correo", "rol" } }
  ```
- Para los endpoints protegidos, envía el token en el header:
  ```
  Authorization: Bearer <token>
  ```
- El `usuarioId` de una reserva **nunca se toma del cuerpo de la petición**: siempre se deriva del token autenticado, para que nadie pueda reservar en nombre de otro usuario.
- Para eliminar una reserva, el backend verifica que quien hace la petición sea **administrador o el dueño de esa reserva**; cualquier otro caso responde `403`.
- Las contraseñas se guardan con BCrypt, nunca en texto plano.

### Matriz de autorización

| Endpoint | Método | Acceso |
|---|---|---|
| `/api/auth/login` | POST | Público |
| `/api/usuarios` | POST | Público (registro) |
| `/api/usuarios`, `/api/usuarios/{id}` | GET | Público |
| `/api/usuarios/{id}` | PUT | Público |
| `/api/usuarios/{id}` | DELETE | **Solo rol `ADMINISTRADOR`** |
| `/api/espacios` | GET, POST | Público |
| `/api/espacios/{id}` | GET, PUT | Público |
| `/api/espacios/{id}` | DELETE | Requiere sesión (cualquier rol) |
| `/api/reservas` | GET | Público |
| `/api/reservas` | POST | Requiere sesión (cualquier rol) |
| `/api/reservas/{id}` | PUT | Requiere sesión (cualquier rol) |
| `/api/reservas/{id}` | DELETE | Rol `ADMINISTRADOR`, **o** el propio usuario dueño de esa reserva |

## Reglas de negocio de las reservas (`ServiceReserva`)

1. **Horario válido**: solo entre las 9:00 a. m. y las 10:00 p. m.
2. **Separación mínima de 5 horas**: dos reservas del mismo espacio el mismo día deben tener al menos 5 horas de diferencia.
3. **Una reserva por usuario**: un usuario no puede tener más de una reserva activa simultáneamente.
4. La fecha de la reserva no puede ser anterior a hoy.

Todas se validan en el servidor (no solo en el frontend) y responden con `400` y un mensaje descriptivo si se incumplen.

## Formato de errores

Todas las respuestas de error siguen el mismo formato JSON:

```json
{ "status": 400, "message": "Las reservas solo son validas entre las 9:00 a.m. y las 10:00 p.m.", "errors": null, "timestamp": "..." }
```

Para errores de validación de campos (`@Valid`), `errors` incluye un mapa `{ "campo": "mensaje" }`.

| Código | Cuándo ocurre |
|---|---|
| 400 | Regla de negocio incumplida o datos inválidos |
| 401 | Falta el token o es inválido/expiró |
| 403 | Autenticado pero sin el rol requerido (p. ej. intentar eliminar sin ser administrador) |
| 404 | El recurso no existe |
| 500 | Error inesperado del servidor |
