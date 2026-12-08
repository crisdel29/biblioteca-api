# Biblioteca Universitaria API

API RESTful para gestionar la biblioteca de una universidad: catálogo de libros, préstamos y devoluciones, historial de cada lector y cuentas de usuario con control de acceso por rol (**ADMIN** y **USUARIO**).
Proyecto final del curso **Desarrollo de los Componentes del Negocio** (IDAT).

| Tecnología | Uso |
|---|---|
| Java 21 + Spring Boot 4 | API REST con arquitectura por capas |
| Spring Data JPA + Hibernate | Persistencia, relaciones 1:N y N:M, consultas derivadas y JPQL |
| PostgreSQL | Base de datos relacional |
| Spring Security + JWT (jjwt 0.12) | Login sin sesión, refresh token, roles y filtro JWT personalizado |
| Bean Validation | `@NotBlank`, `@Size`, `@Pattern`, `@Email` y dos validaciones personalizadas |
| MapStruct + DTO (records) | Las entidades nunca salen por la API |
| springdoc-openapi (Swagger) | Documentación interactiva de todos los endpoints |
| JUnit 5 + Mockito | Pruebas unitarias de las reglas de préstamo |
| Postman | Colección de 71 pruebas con aserciones automáticas |

---

## 1. Requisitos

- **JDK 21** (`java -version`)
- **PostgreSQL 14 o superior** (pgAdmin opcional)
- Maven **no** hace falta: el proyecto trae Maven Wrapper (`mvnw` / `mvnw.cmd`)
- **Postman** para ejecutar la colección de pruebas

## 2. Instalación y ejecución

### 2.1 Clonar el repositorio

```bash
git clone https://github.com/<usuario>/<repositorio>.git
cd <repositorio>
```

### 2.2 Crear la base de datos

```bash
psql -U postgres -f database/01_crear_base_datos.sql
```

O en pgAdmin: clic derecho en **Databases → Create → Database…**, nombre `biblioteca`.

> Las tablas **no** se crean a mano: Hibernate las crea al arrancar (`spring.jpa.hibernate.ddl-auto=update`).
> `database/02_tablas.sql` tiene el mismo esquema como referencia.

### 2.3 Configurar las credenciales

Copia `.en` como `.env` (en la misma carpeta que `pom.xml`) y escribe tu contraseña de PostgreSQL:

```properties
DB_NAME=biblioteca
DB_USER=postgres
DB_PASSWORD=Operador1*
JWT_SECRET=cambia-este-secreto-por-uno-largo-de-al-menos-32-caracteres
```

El archivo `.env` está en `.gitignore`: las claves nunca se suben a GitHub. También puedes definir las mismas variables en el sistema o en IntelliJ (*Run → Edit Configurations → Environment variables*).

| Variable | Valor por defecto | Descripción |
|---|---|---|
| `DB_HOST` / `DB_PORT` / `DB_NAME` | `localhost` / `5432` / `biblioteca` | Conexión a PostgreSQL |
| `DB_USER` / `DB_PASSWORD` | `postgres` / `postgres` | Credenciales de PostgreSQL |
| `JWT_SECRET` | valor de desarrollo | Clave HS256, mínimo 32 caracteres |
| `JWT_EXPIRACION_MINUTOS` | `60` | Vida del token de acceso |
| `JWT_REFRESH_EXPIRACION_MINUTOS` | `10080` (7 días) | Vida del refresh token |
| `ADMIN_USER` / `ADMIN_PASSWORD` / `ADMIN_EMAIL` | `admin` / `Admin123*` / `admin@biblioteca.edu.pe` | Bibliotecario ADMIN inicial |
| `CARGAR_DATOS_DEMO` | `true` | Carga 7 libros de ejemplo la primera vez |

Reglas de préstamo (en `application.properties`): plazo por defecto **7 días**, máximo **15 días**, máximo **3 préstamos activos** por usuario y multa de **S/ 0.50 por día** de retraso.

### 2.4 Ejecutar

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

O desde IntelliJ: ejecutar `BibliotecaApplication`.

Al arrancar, la aplicación crea las tablas, los roles **ADMIN** y **USUARIO**, el bibliotecario **`admin` / `Admin123*`** y un catálogo de ejemplo.

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html` (iniciar sesión, copiar el `token` y pegarlo en **Authorize**)

### 2.5 Pruebas unitarias y JAR

```bash
./mvnw test                 # 11 pruebas de las reglas de préstamo y devolución
./mvnw clean package        # genera target/biblioteca-0.0.1-SNAPSHOT.jar
java -jar target/biblioteca-0.0.1-SNAPSHOT.jar
```

---

## 3. Arquitectura

```
src/main/java/pe/edu/idat/biblioteca
├── config/        SecurityConfig, Cors, AppProperties, OpenApiConfig, DataInitializer
├── controller/    Endpoints REST: Auth, Libro, Categoria, Prestamo, Usuario
├── service/       Interfaces de los casos de uso
│   └── impl/      Reglas de negocio y transacciones (@Transactional)
├── repository/    Spring Data JPA: consultas derivadas, @Query JPQL, @EntityGraph, paginación
├── model/         Entidades JPA: Usuario, Rol, Libro, Categoria, Prestamo (+ enums)
├── dto/           request/ (con validaciones) y response/ (records)
├── mapper/        MapStruct entidad → DTO
├── validation/    Validaciones personalizadas: @AnioNoFuturo, @TituloDistintoDeAutor
├── security/      JwtService, JwtAuthenticationFilter, UsuarioDetailsService, respuestas 401/403, PrestamoSeguridad
└── exception/     Excepciones de negocio y GlobalExceptionHandler (@RestControllerAdvice)
```

Flujo de una petición: **filtro JWT → Controller (valida DTO y rol) → Service (reglas + transacción) → Repository → PostgreSQL**, y de vuelta **entidad → Mapper → DTO → JSON**.

## 4. Modelo de datos

![Diagrama de entidades](docs/diagrama-entidades.png)

| Relación | Tipo | Implementación JPA |
|---|---|---|
| Usuario ↔ Rol | **N : M** | `@ManyToMany` + `@JoinTable(name = "usuario_rol")` |
| Usuario → Préstamo (lector) | 1 : N | `@OneToMany(mappedBy = "usuario")` / `@ManyToOne usuario_id` |
| Usuario → Préstamo (ADMIN que registra) | 1 : N | `@ManyToOne registrado_por_id` (auditoría) |
| Libro → Préstamo | 1 : N | `@ManyToOne libro_id` en Préstamo |
| Categoría → Libro | 1 : N | `@ManyToOne categoria_id` en Libro |

Integridad: `username`, `correo`, `codigo_universitario`, `isbn` y nombres de rol y categoría son únicos. `Libro` usa **`@Version`** (bloqueo optimista) para que dos préstamos simultáneos del último ejemplar no dejen el stock en negativo. Los montos usan `NUMERIC(8,2)` / `BigDecimal`. Los libros se dan de baja lógicamente para conservar el historial.

## 5. Seguridad

- **Login** `POST /api/auth/login`: valida usuario y contraseña (BCrypt) y devuelve un **token de acceso** (60 min, con los roles) y un **refresh token** (7 días), firmados con HS256.
- **Sin sesión** (`STATELESS`): cada petición envía `Authorization: Bearer <token>`.
- **Filtro personalizado** `JwtAuthenticationFilter`: valida firma, vencimiento y tipo de token, y recarga el usuario de la base en cada petición. Por eso, si el ADMIN desactiva a alguien o le cambia los roles, el cambio aplica al instante.
- **Refresh** `POST /api/auth/refresh`: tokens nuevos sin pedir la contraseña. Un refresh token no abre endpoints y un token de acceso no sirve como refresh.
- **Autorización en dos niveles**: reglas por URL en `SecurityFilterChain` y reglas por método con `@PreAuthorize` / `@Secured`.
- **Regla a nivel de registro**: un USUARIO solo puede ver **sus** préstamos (`@prestamoSeguridad.esDueno(#id, authentication.name)`).
- **Respuestas personalizadas**: 401 y 403 en JSON con el mismo formato que el resto de errores.

| Acción | Público | USUARIO | ADMIN |
|---|:-:|:-:|:-:|
| Login, refresh, registrarse | ✔ | ✔ | ✔ |
| Consultar catálogo y categorías | | ✔ | ✔ |
| Ver mi historial, mi resumen y mi perfil; cambiar mi contraseña | | ✔ | ✔ |
| Ver un préstamo por id | | solo si es suyo | ✔ |
| **Agregar**, editar o dar de baja libros; crear categorías | | | ✔ |
| **Registrar préstamos** y devoluciones; ver todos los préstamos y vencidos | | | ✔ |
| Gestionar usuarios y roles; ranking de libros más prestados | | | ✔ |

## 6. Endpoints

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/login` | Público | Iniciar sesión |
| POST | `/api/auth/refresh` | Público | Renovar tokens |
| POST | `/api/auth/register` | Público | Registrarse (rol USUARIO) |
| GET | `/api/categorias` | ADMIN, USUARIO | Listar categorías |
| POST | `/api/categorias` | ADMIN | Crear categoría |
| GET | `/api/libros?texto=&categoriaId=&soloDisponibles=&page=&size=&sort=` | ADMIN, USUARIO | Catálogo paginado con filtros |
| GET | `/api/libros/{id}` | ADMIN, USUARIO | Ver libro |
| POST | `/api/libros` | ADMIN | Agregar libro |
| PUT | `/api/libros/{id}` | ADMIN | Editar libro |
| DELETE | `/api/libros/{id}` | ADMIN | Dar de baja (si no tiene préstamos activos) |
| GET | `/api/libros/mas-prestados?top=` | ADMIN | Ranking de libros más prestados |
| POST | `/api/prestamos` | ADMIN | Registrar préstamo |
| PATCH | `/api/prestamos/{id}/devolucion` | ADMIN | Registrar devolución (calcula retraso y multa) |
| GET | `/api/prestamos?estado=` | ADMIN | Listar préstamos (ACTIVO / DEVUELTO) |
| GET | `/api/prestamos/vencidos` | ADMIN | Préstamos vencidos sin devolver |
| GET | `/api/prestamos/{id}` | ADMIN o dueño | Ver un préstamo |
| GET | `/api/prestamos/mis-prestamos?estado=` | ADMIN, USUARIO | **Mi historial de préstamos** |
| GET | `/api/prestamos/mi-resumen` | ADMIN, USUARIO | Préstamos activos, vencidos y cupos libres |
| POST | `/api/usuarios` | ADMIN | Crear usuario con roles |
| GET | `/api/usuarios` | ADMIN | Listar usuarios |
| GET | `/api/usuarios/{id}` | ADMIN | Ver usuario |
| GET | `/api/usuarios/{id}/prestamos` | ADMIN | Historial de un usuario |
| PATCH | `/api/usuarios/{id}/roles` | ADMIN | Cambiar roles |
| PATCH | `/api/usuarios/{id}/estado` | ADMIN | Activar o desactivar |
| GET | `/api/roles` | ADMIN | Listar roles |
| GET | `/api/usuarios/me` | Autenticado | Mi perfil |
| PUT | `/api/usuarios/me/password` | Autenticado | Cambiar mi contraseña |

### Ejemplos de entrada y salida

**Login**

```http
POST /api/auth/login
Content-Type: application/json

{ "username": "admin", "password": "Admin123*" }
```

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "expiraEnSegundos": 3600,
  "username": "admin",
  "roles": ["ADMIN"]
}
```

**Agregar libro** (ADMIN)

```http
POST /api/libros
Authorization: Bearer <token>

{
  "isbn": "9780132350884", "titulo": "Clean Code", "autor": "Robert C. Martin",
  "editorial": "Prentice Hall", "anioPublicacion": 2008, "categoriaId": 1, "ejemplaresTotales": 3
}
```

```json
{
  "id": 1, "isbn": "9780132350884", "titulo": "Clean Code", "autor": "Robert C. Martin",
  "editorial": "Prentice Hall", "anioPublicacion": 2008, "categoria": "Ingeniería de software",
  "ejemplaresTotales": 3, "ejemplaresDisponibles": 3, "disponible": true
}
```

**Registrar préstamo** (ADMIN)

```http
POST /api/prestamos
Authorization: Bearer <token>

{ "usuarioId": 2, "libroId": 1, "dias": 10, "observacion": "Ejemplar en buen estado" }
```

```json
{
  "id": 1, "usuarioId": 2, "usuario": "estudiante01", "nombreUsuario": "Ana Torres Quispe",
  "libroId": 1, "libro": "Clean Code", "isbn": "9780132350884",
  "fechaPrestamo": "2026-12-07", "fechaVencimiento": "2026-12-17", "fechaDevolucion": null,
  "estado": "ACTIVO", "vencido": false, "diasRetraso": 0, "multa": 0.00,
  "observacion": "Ejemplar en buen estado"
}
```

**Registrar devolución** (ADMIN) → `PATCH /api/prestamos/1/devolucion`

```json
{ "id": 1, "estado": "DEVUELTO", "fechaDevolucion": "2026-12-20", "diasRetraso": 3, "multa": 1.50, "...": "..." }
```

**Catálogo paginado** → `GET /api/libros?texto=java&page=0&size=5`

```json
{
  "contenido": [ { "id": 2, "titulo": "Effective Java", "autor": "Joshua Bloch", "ejemplaresDisponibles": 2, "disponible": true } ],
  "pagina": 0, "tamanio": 5, "totalElementos": 1, "totalPaginas": 1, "ultima": true
}
```

**Error de validación (400)**

```json
{
  "type": "about:blank", "title": "Solicitud inválida", "status": 400, "detail": "Hay datos incorrectos",
  "instance": "/api/libros",
  "errores": [
    "El título y el autor no pueden ser iguales",
    "anioPublicacion: El año de publicación no puede ser posterior al año actual",
    "isbn: El ISBN debe tener 10 caracteres o 13 dígitos (empieza con 978 o 979), sin guiones"
  ]
}
```

**Sin permiso (403)**

```json
{ "type": "about:blank", "title": "Acceso denegado", "status": 403,
  "detail": "Tu rol no tiene permiso para esta operación", "instance": "/api/libros" }
```

### Códigos de respuesta

| Código | Cuándo |
|---|---|
| 200 / 201 / 204 | Consulta, creación o baja correcta |
| 400 | Datos inválidos, JSON mal formado, valor de enum o parámetro incorrecto |
| 401 | Sin token, token inválido o vencido, credenciales incorrectas, usuario desactivado |
| 403 | El rol no tiene permiso, o el préstamo no es del usuario |
| 404 | Libro, usuario, categoría o préstamo inexistente |
| 409 | Dato duplicado, mismo libro ya prestado al usuario, o modificación simultánea (`@Version`) |
| 422 | Regla de negocio: sin ejemplares, préstamos vencidos, límite de 3 préstamos, plazo > 15 días, devolver dos veces… |
| 500 | Error inesperado (se registra en el log, sin exponer detalles) |

## 7. Pruebas

### Postman

1. Postman → **Import** → `postman/Biblioteca.postman_collection.json` y `postman/Biblioteca.postman_environment.json`.
2. Elegir el entorno **Biblioteca - Local** (arriba a la derecha).
3. Con la API corriendo: abrir la colección → **Run collection** → **Run**.

La colección tiene **71 peticiones en 6 carpetas**: autenticación, usuarios y roles, categorías, libros, préstamos y devoluciones, y gestión de cuentas. Cada petición verifica el código HTTP y el contenido con `pm.test`, y guarda los tokens e ids que usan las siguientes. Cubre los casos correctos y todos los errores (400, 401, 403, 404, 409, 422). Crea sus propios datos con un sufijo único, así que se puede ejecutar varias veces.

Desde la terminal (opcional):

```bash
npx newman run postman/Biblioteca.postman_collection.json -e postman/Biblioteca.postman_environment.json
```

### Pruebas unitarias

`src/test/java/.../PrestamoServiceImplTest.java` prueba con JUnit 5 y Mockito las reglas de préstamo (stock, vencidos, límite, plazo, mismo libro) y de devolución (multa por retraso, doble devolución). Se ejecutan con `./mvnw test`.

## 8. Estructura del repositorio

```
├── database/          Scripts SQL: crear base, esquema de referencia, consultas útiles, reinicio
├── docs/              Diagrama de entidades (PNG y fuente Graphviz)
├── postman/           Colección y entorno de Postman
├── src/main/java      Código fuente
├── src/main/resources application.properties
├── src/test/java      Pruebas unitarias
├── .env.example       Plantilla de variables de entorno
├── pom.xml
└── README.md
```

## 9. Integrantes

| Integrante | Código |
|---|---|
Cristhian Paolo Moreno Silva
