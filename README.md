# API REST de control escolar

Proyecto de aprendizaje para construir una API HTTP con Spring Boot y Spring Framework, sin vistas HTML ni páginas renderizadas por el servidor. La API administra información de alumnos, guarda fotos, persiste datos en PostgreSQL y protege sus rutas con tokens JWT.

## Objetivos del proyecto

- Practicar el diseño de endpoints REST y el uso de los métodos HTTP.
- Separar responsabilidades entre controladores, servicios, repositorios y entidades.
- Validar datos recibidos y devolver respuestas JSON consistentes.
- Usar Spring Data JPA para persistir información en PostgreSQL.
- Autenticar usuarios y autorizar operaciones mediante JWT Bearer y roles.
- Explorar documentación interactiva con OpenAPI/Swagger.

## Tecnologías

- Java 27 (versión configurada en el toolchain de Gradle).
- Spring Boot 4.2.1 y Gradle Wrapper.
- Spring MVC, Spring Data JPA, Spring Security y validación Jakarta.
- Spring HATEOAS para la respuesta de alumnos paginados.
- PostgreSQL.
- JWT firmado con HMAC-SHA256 (HS256).
- Springdoc OpenAPI / Swagger UI.

## Estructura y flujo de una petición

El proyecto sigue una separación por capas. Una petición HTTP llega al controlador, este delega la operación al servicio, y el servicio consulta o modifica la base de datos a través de un repositorio:

```text
Cliente HTTP → Controller → Service → Repository → PostgreSQL
                     ↓          ↓
                respuesta JSON  lógica de aplicación
```

- `controllers`: define rutas HTTP y códigos de respuesta. `@RestController` indica que los resultados se escriben directamente en el cuerpo de la respuesta, normalmente como JSON.
- `services`: concentra operaciones de aplicación, como gestionar alumnos, fotos y emisión de tokens.
- `repositories`: interfaces de Spring Data JPA para consultar y guardar entidades sin implementar manualmente el acceso básico a datos.
- `entities`: clases persistidas como tablas, por ejemplo `Alumno` y `Usuario`.
- `models`: objetos usados para recibir peticiones y construir respuestas; no todos representan tablas.
- `config`: configuración de seguridad y documentación OpenAPI.

Por ejemplo, `AlumnosController` recibe y valida la petición, `AlumnoService` aplica la lógica de fotos y persistencia, y `AlumnoRepository` accede a la tabla `alumnos`. No hay controladores de vistas ni plantillas; la interfaz cliente puede ser Swagger, una aplicación web independiente, una app móvil o cualquier cliente HTTP.

## Requisitos y ejecución local

Se necesita un JDK 27 y PostgreSQL. Gradle se ejecuta mediante el wrapper incluido, por lo que no hace falta instalar Gradle por separado.

La aplicación espera una base de datos llamada `curso_java` en `localhost:5432` y un usuario de PostgreSQL llamado `curso`. Por ejemplo, desde `psql` como administrador se pueden crear así:

```sql
CREATE ROLE curso LOGIN PASSWORD 'curso';
CREATE DATABASE curso_java OWNER curso;
```

La contraseña predeterminada de desarrollo también está configurada como `curso`. Para usar otra contraseña, expórtala antes de iniciar la aplicación:

```bash
export AGENDA_BD_CONTRASENA='tu_contrasena'
```

Desde la raíz del proyecto:

```bash
./gradlew bootRun
```

La API queda disponible normalmente en `http://localhost:8080`. Hibernate tiene configurado `spring.jpa.hibernate.ddl-auto=update`: puede crear o actualizar tablas dentro de la base de datos, pero la base de datos y el usuario de PostgreSQL deben existir antes de arrancar.

Comandos útiles:

```bash
./gradlew test       # ejecutar las pruebas
./gradlew build      # compilar y empaquetar el proyecto
```

## Configuración relevante

La configuración local se encuentra en `src/main/resources/application.properties`:

| Propiedad | Uso |
| --- | --- |
| `spring.datasource.url` | Conexión a PostgreSQL (`curso_java` en localhost). |
| `spring.datasource.username` | Usuario de la base de datos (`curso`). |
| `AGENDA_BD_CONTRASENA` | Variable de entorno para reemplazar la contraseña predeterminada de PostgreSQL. |
| `alumnos.fotos` | Directorio base para guardar fotos (`datos`). |
| `spring.servlet.multipart.max-file-size` | Tamaño máximo de cada archivo (2 MB). |
| `escuela.jwt.secreto` | Secreto compartido para firmar y validar tokens. |

El secreto JWT del archivo de propiedades es solo para desarrollo. En un entorno real debe proporcionarse fuera del repositorio mediante configuración segura (por ejemplo, con la variable `ESCUELA_JWT_SECRETO`), tener al menos 32 bytes y no reutilizarse entre ambientes. Cambiarlo invalida los tokens firmados con el valor anterior.

## Autenticación y autorización

La API es stateless: no mantiene una sesión de usuario ni depende de cookies. El flujo es:

1. Enviar correo y contraseña a `POST /token/autenticar`.
2. `UsuarioService` busca al usuario en la tabla `usuarios` e implementa `UserDetailsService` para Spring Security.
3. Spring comprueba la contraseña mediante el `PasswordEncoder` configurado.
4. Si las credenciales son válidas, `TokenService` firma un JWT HS256 con el correo como sujeto y el rol en la claim `rol`. El token vence en una hora.
5. Incluir el token en cada petición protegida con `Authorization: Bearer <token>`.

Los valores de rol que admite el modelo son `USUARIO` y `ADMIN`. `UsuarioService` los convierte en autoridades `ROLE_USUARIO` y `ROLE_ADMIN`; las operaciones de escritura de alumnos requieren `ADMIN`. Las consultas de alumnos requieren un token válido.

Los usuarios deben existir previamente en la tabla `usuarios`; este proyecto no ofrece una ruta REST para registrar usuarios. La contraseña almacenada debe estar codificada con el `PasswordEncoder` delegado de Spring (por ejemplo, con el prefijo `{bcrypt}`), no guardada en texto plano.

### Rutas de la API

| Método | Ruta | Acceso | Descripción |
| --- | --- | --- | --- |
| `POST` | `/token/autenticar` | Público | Valida credenciales y devuelve un JWT. |
| `GET` | `/alumnos/findAll` | Token válido | Devuelve todos los alumnos. |
| `GET` | `/alumnos/findAllperPage` | Token válido | Devuelve alumnos paginados como `PagedModel` con HATEOAS. Acepta parámetros de `Pageable`; por defecto, tamaño 10 y orden por `id`. |
| `GET` | `/alumnos/findBy/{id}` | Token válido | Busca un alumno por su identificador. |
| `POST` | `/alumnos/guardar` | Rol `ADMIN` | Crea un alumno; recibe campos de formulario y una foto opcional. |
| `PUT` | `/alumnos/actualizar/{id}` | Rol `ADMIN` | Actualiza los campos de un alumno y opcionalmente su foto. |
| `DELETE` | `/alumnos/delete/{id}` | Rol `ADMIN` | Elimina un alumno. |

Las rutas actuales usan nombres de acción como `findAll` y `guardar`, en lugar de una única ruta de colección como `GET /alumnos` y `POST /alumnos`. Esto refleja el estado actual del proyecto; se puede refactorizar más adelante hacia convenciones REST más uniformes.

### Ejemplo: solicitar un token

Usa una cuenta previamente creada en la tabla `usuarios`:

```bash
curl -X POST http://localhost:8080/token/autenticar \
  -H 'Content-Type: application/json' \
  -d '{"correo":"admin@escuela.local","contrasena":"tu_contrasena"}'
```

La respuesta tiene esta forma:

```json
{
  "token": "<jwt>",
  "tipo": "Bearer",
  "expiraEnSegundos": 3600
}
```

### Ejemplo: consultar alumnos con el token

```bash
curl http://localhost:8080/alumnos/findAll \
  -H 'Authorization: Bearer <jwt>'
```

Para paginar, por ejemplo: `GET /alumnos/findAllperPage?page=0&size=10&sort=id,asc`.

## Crear o actualizar alumnos

`POST /alumnos/guardar` y `PUT /alumnos/actualizar/{id}` reciben `multipart/form-data`, no JSON, porque también pueden incluir el campo de archivo `foto`. Envían los campos `nombre`, `apellidos`, `fechaNacimiento`, `matricula`, `grado`, `grupo` y, opcionalmente, `foto`.

Validaciones definidas por `AlumnoRequest`:

| Campo | Regla |
| --- | --- |
| `nombre` | Obligatorio, de 3 a 20 letras sin espacios. |
| `apellidos` | Obligatorio, de 3 a 20 letras y espacios. |
| `fechaNacimiento` | Formato `AAAA-MM-DD`. |
| `matricula` | Una letra mayúscula, guion y tres dígitos; por ejemplo, `A-006`. |
| `grado` | Número del 1 al 6. |
| `grupo` | `A`, `B` o `C`. |
| `foto` | Archivo opcional; el límite configurado es 2 MB. |

Ejemplo de creación:

```bash
curl -X POST http://localhost:8080/alumnos/guardar \
  -H 'Authorization: Bearer <jwt>' \
  -F 'nombre=Juanita' \
  -F 'apellidos=Hernandez' \
  -F 'fechaNacimiento=2015-09-09' \
  -F 'matricula=A-006' \
  -F 'grado=1' \
  -F 'grupo=B' \
  -F 'foto=@/ruta/a/foto.jpg'
```

Las fotos se guardan bajo `datos/<id>/` con el nombre `profilefoto` y, si el archivo original tiene extensión, se conserva en el nombre (por ejemplo, `profilefoto.jpg`). Al guardar otro formato se intentan eliminar los archivos anteriores que coincidan con `profilefoto.*`.

## Respuestas y validaciones

Las respuestas de alumnos usan una envoltura común con `mensaje`, `datos` y `errores`. Cuando hay errores de validación, `errores` puede incluir objetos con `campo` y `mensaje`. La respuesta al autenticar tiene su propio formato con el token, el tipo y el tiempo de expiración.

## Swagger / OpenAPI

Con la aplicación en ejecución, abre:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Especificación OpenAPI: `http://localhost:8080/v3/api-docs`

En Swagger UI puedes usar **Authorize** para ingresar el JWT. Las solicitudes a rutas protegidas se enviarán con autenticación Bearer.

## El bean `Clock` y el vencimiento del token

En `SeguridadConfig`, el método `reloj()` marcado con `@Bean` registra un objeto `Clock` en el contenedor de Spring:

```java
@Bean
public Clock reloj() {
    return Clock.systemUTC();
}
```

Spring inyecta ese objeto en el constructor de `TokenService`. El servicio lo usa con `Instant.now(reloj)` para obtener la hora actual en UTC y calcular la expiración del JWT. El bean no crea ni valida tokens por sí mismo: proporciona una fuente de tiempo; además, poder sustituirla por un reloj fijo facilita pruebas deterministas.