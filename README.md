# Sonido Vivo — Backend

API REST de Sonido Vivo, tienda de instrumentos y audio. Corresponde a la Evaluación Parcial 3 de DSY1104 Desarrollo Full Stack II (Duoc UC, 2026-2): backend con lógica de negocio, CRUD documentado en Swagger y autenticación JWT con roles, integrado con el frontend React.

- Frontend: [MainSteps/sonido-vivo-fullstack](https://github.com/MainSteps/sonido-vivo-fullstack)
- Colección Postman: [`postman/SonidoVivo-EP3.postman_collection.json`](postman/SonidoVivo-EP3.postman_collection.json)

El front que consume esta API ([sonido-vivo-fullstack](https://github.com/MainSteps/sonido-vivo-fullstack)) es React + Vite + axios. En desarrollo corre en `http://localhost:5173`. La variable `VITE_API_URL` debe incluir el prefijo `/api/v1` (en local: `http://localhost:8080/api/v1`).

## Stack

| Pieza | Tecnología |
| --- | --- |
| Lenguaje | Java 21 |
| Framework | Spring Boot 3.5 |
| Persistencia | PostgreSQL (producción), H2 en memoria (perfil `dev`), Spring Data JPA y Flyway |
| Seguridad | Spring Security, JWT y roles `ADMIN` y `CLIENTE`; contraseñas con BCrypt |
| Validación | Bean Validation y manejo global de excepciones |
| Documentación | springdoc-openapi (Swagger UI) |
| Pruebas | JUnit 5 y Mockito |
| Construcción | Maven (wrapper `./mvnw` o `mvnw.cmd`) |

## Arquitectura

Arquitectura monolítica por capas. El paquete base es `cl.sonidovivo.api`:

```text
cl.sonidovivo.api
├── config        # configuración de la aplicación (CORS, OpenAPI, perfiles)
├── security      # JWT, filtros y reglas de autorización
├── controller    # endpoints REST
├── service       # lógica de negocio
├── repository    # acceso a datos (Spring Data JPA)
├── entity        # entidades JPA
├── dto           # objetos de transferencia y validación
├── mapper        # conversión entre entidad y DTO
└── exception     # manejo global de errores
```

El perfil activo por defecto es `dev` (H2 en modo PostgreSQL). En el servidor de producción se usa el perfil `prod` con PostgreSQL y variables de entorno.

## Cómo ejecutarlo en local

Requisitos: **Java 21**. No hace falta Docker Compose para desarrollar: el perfil `dev` usa H2 en memoria.

1. Clona el repositorio y entra al directorio del proyecto:

   ```bash
   git clone https://github.com/MainSteps/sonido-vivo-backend.git
   cd sonido-vivo-backend
   ```

2. Compila y ejecuta los tests:

   ```bash
   ./mvnw clean verify
   ```

   En Windows:

   ```bash
   mvnw.cmd clean verify
   ```

3. Arranca la API:

   ```bash
   ./mvnw spring-boot:run
   ```

La API queda en `http://127.0.0.1:8080`. La consola H2 está en [`/h2-console`](http://127.0.0.1:8080/h2-console) (solo perfil `dev`). La documentación interactiva está en [Swagger UI](http://127.0.0.1:8080/swagger-ui.html) (`/swagger-ui.html`); usa **Authorize** con `Bearer <token>` para probar rutas protegidas.

### Health check

```bash
curl http://127.0.0.1:8080/api/health
```

Respuesta esperada:

```json
{"status":"UP","app":"sonido-vivo-backend"}
```

### Perfiles

| Perfil | Base de datos | Uso |
| --- | --- | --- |
| `dev` (por defecto) | H2 en memoria | Desarrollo y revisión local. Crea el ADMIN de prueba y carga los 6 productos iniciales con Flyway. |
| `prod` | PostgreSQL | Servidor. Toda la configuración sale de variables de entorno (`.env.example`). |

### Usuarios de prueba (solo desarrollo)

En el perfil `dev`, al arrancar la app el `AdminSeeder` crea un `ADMIN` si no existe ese email. Los valores por defecto están en `application-dev.yml` (no en Flyway ni en prod):

| Rol | Email | Contraseña |
| --- | --- | --- |
| `ADMIN` | `admin@sonidovivo.cl` | `Admin123!` |

Para probar el rol `CLIENTE`, registra un usuario con `POST /api/v1/auth/registro`: todo registro nuevo queda como `CLIENTE`.

En **producción** no hay estos defaults: define `ADMIN_EMAIL` y `ADMIN_PASSWORD` en el entorno si quieres un admin inicial; si faltan, no se crea ninguno.

## Roles

| Rol | Puede |
| --- | --- |
| Público (sin token) | Ver productos, registrarse, iniciar sesión y enviar mensajes de contacto. |
| `CLIENTE` | Lo mismo que el público, con sesión iniciada. |
| `ADMIN` | Además, crear, editar y eliminar productos y leer los mensajes de contacto. |

Sin token una ruta protegida responde `401`; con un token de un rol sin permiso responde `403`.

## Endpoints

Las rutas de negocio están versionadas bajo `/api/v1`. El healthcheck `GET /api/health` **no se versiona**.

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/api/health` | Estado de la API (sin versionar) | Público |
| `POST` | `/api/v1/auth/registro` | Registro de usuario | Público |
| `POST` | `/api/v1/auth/login` | Inicio de sesión; devuelve un JWT | Público |
| `GET` | `/api/v1/productos` | Listar productos | Público |
| `GET` | `/api/v1/productos/{id}` | Obtener un producto | Público |
| `POST` | `/api/v1/productos` | Crear producto | `ADMIN` |
| `PUT` | `/api/v1/productos/{id}` | Actualizar producto | `ADMIN` |
| `DELETE` | `/api/v1/productos/{id}` | Eliminar producto | `ADMIN` |
| `POST` | `/api/v1/contacto` | Enviar mensaje de contacto | Público |
| `GET` | `/api/v1/contacto` | Listar mensajes de contacto | `ADMIN` |

El token JWT se envía en la cabecera `Authorization: Bearer <token>`. Toda ruta bajo `/api` no listada en la tabla (incluida cualquier ruta futura bajo `/api/v1`) exige token (JWT válido); sin autenticación responde 401.

### Ejemplos rápidos (perfil `dev`)

```bash
# Listar productos (público)
curl http://127.0.0.1:8080/api/v1/productos

# Login admin de prueba
curl -X POST http://127.0.0.1:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"admin@sonidovivo.cl\",\"password\":\"Admin123!\"}"

# Crear producto (sustituye TOKEN por el JWT del login)
curl -X POST http://127.0.0.1:8080/api/v1/productos \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"nombre\":\"Guitarra\",\"precio\":150000,\"stock\":3,\"categoria\":\"cuerdas\"}"
```

## Colección Postman

Importa [`postman/SonidoVivo-EP3.postman_collection.json`](postman/SonidoVivo-EP3.postman_collection.json) en Postman. Se generó desde Swagger (`/v3/api-docs`) y está ordenada en carpetas: Autenticación, Productos, Contacto y Salud.

1. Levanta la API en perfil `dev`.
2. En las variables de la colección completa `email` y `password` con el usuario ADMIN de desarrollo. El archivo no trae contraseñas.
3. Ejecuta **Iniciar sesión**: su test guarda el JWT en la variable `token` y el resto de las peticiones lo envía como `Bearer {{token}}`.
4. **Crear producto** guarda el id creado en `productoId`, que usan **Actualizar** y **Eliminar**.

`baseUrl` vale `http://localhost:8080/api/v1` y `servidor` vale `http://localhost:8080` (para `/api/health`). Para registrar un cliente completa `clienteEmail` y `clientePassword`.

También se puede correr completa desde la terminal con [newman](https://www.npmjs.com/package/newman), pasando las credenciales por línea de comando:

```bash
npx newman run postman/SonidoVivo-EP3.postman_collection.json \
  --env-var email=<correo-admin> --env-var password=<contraseña-admin> \
  --env-var clienteEmail=<correo-cliente> --env-var clientePassword=<contraseña-cliente>
```

## Pruebas

El proyecto incluye tests unitarios (Mockito en services) y de integración (MockMvc, Spring Boot context):

| Área | Ubicación | Qué cubren |
| --- | --- | --- |
| Productos | `ProductoServiceTest`, `ProductoControllerTest` | CRUD, validación 400, 404 |
| Auth | `AuthServiceTest`, `AuthControllerTest`, `AuthIntegrationTest` | Registro, login, 401, 409 |
| Contacto | `ContactoServiceTest`, `ContactoControllerTest` | Alta y listado |
| Seguridad | `SecurityIntegrationTest` | JWT 401/403, CORS, rutas públicas |

Ejecutar todo el paquete de pruebas:

```bash
./mvnw clean verify
```

En Windows: `mvnw.cmd clean verify`.

## Variables de entorno (perfil `prod`)

Están definidas en `.env.example` con valores de ejemplo. No subas nunca un `.env` con secretos reales.

| Variable | Uso | Formato o ejemplo (no secreto) |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | Perfil de Spring | `prod` en el servidor; si no se define, arranca `dev` |
| `DB_URL` | JDBC de PostgreSQL 16 | `jdbc:postgresql://db:5432/<bd>` (`db` es el servicio Postgres del compose del servidor) |
| `DB_USER` | Usuario de la base | `<usuario>` |
| `DB_PASSWORD` | Contraseña de la base | `<contraseña>` |
| `JWT_SECRET` | Clave HS256 para firmar el JWT, de al menos 256 bits y distinta por entorno | `<secreto-aleatorio>` |
| `JWT_EXPIRATION` | Expiración del token en milisegundos | `3600000` |
| `CORS_ORIGINS` | Orígenes permitidos, separados por comas | `<url-del-front>[,<otra>]` |
| `ADMIN_EMAIL` | Email del primer `ADMIN` (opcional; si falta, no se siembra) | `<email-admin>` |
| `ADMIN_PASSWORD` | Contraseña del primer `ADMIN` (obligatoria junto con `ADMIN_EMAIL` para sembrar) | `<contraseña-segura>` |
| `ADMIN_NOMBRE` | Nombre mostrado del admin inicial (opcional) | `Administrador` |

`http://localhost:5173` se permite solo en el perfil `dev`; en el servidor no va. La clave `Admin123!` del README aplica **solo** al perfil `dev`.

## Despliegue en el servidor de demo

La demo corre en un servidor propio dentro de una red privada (Tailscale). No está expuesto a internet. El despliegue es **manual**:

1. Cuando hay una versión lista, se clona `main` en el servidor y se construye con el compose y el Dockerfile **propios del servidor**. Si este repo trae un Dockerfile o un compose, el servidor no los usa. No hay CI, tags ni registro de imágenes.
2. El build es `mvn -B -DskipTests package` con Maven 3.9 y JDK 21 (no usa `mvnw`). Debe quedar **un solo** jar ejecutable en `target/` (el repackage de Spring Boot).
3. El contenedor corre con JRE 21, como usuario no root, con 768 MB de RAM (`MaxRAMPercentage=75`) y sin escritura en disco salvo `/tmp`.
4. La app escucha en `0.0.0.0:8080` dentro del contenedor y se publica como `8081` en la red privada. El front se sirve en el `8080` del mismo servidor.
5. `GET /api/health` es el endpoint de estado.

Reglas que el código debe cumplir para funcionar ahí:

- Todo el estado vive en PostgreSQL. No se guardan archivos en disco local.
- No se llama a servicios externos en tiempo de ejecución; la única dependencia es la base `db`.
- La configuración sale solo de variables de entorno y en el repo no hay secretos: solo `.env.example`, con placeholders.
- El esquema cambia solo con migraciones Flyway nuevas (`V2__...`, `V3__...`), nunca editando una que ya esté en `main`.

## Flujo de trabajo

El equipo trabaja con issues, ramas y pull requests. Cada cambio entra por una rama y un pull request revisado, para dejar el historial de `main` limpio y cerrar issues al fusionar.

1. Crea una rama por issue, con el formato `feat/<n>-descripcion-corta` (por ejemplo `feat/3-crud-productos`). Para correcciones usa `fix/<n>-...`.
2. Abre un pull request hacia `main` e incluye `Closes #<n>` en la descripción.
3. El merge es **squash**. La rama se borra después del merge.

Antes de abrir el PR, confirma que `./mvnw clean verify` pase, que Swagger quedó actualizado si cambiaste endpoints y que no hay secretos en el diff.

## Equipo

Diego, Matías y Michel — Duoc UC, DSY1104 Desarrollo Full Stack II (2026-2).

Licencia [MIT](LICENSE).
