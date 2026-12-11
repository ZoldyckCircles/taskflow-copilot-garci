# Arquitectura de TaskFlow

Esta guía presenta la estructura de la API y el recorrido de una petición para orientar a quien se incorpora al proyecto. La aplicación usa Spring Boot, Java 21, Spring MVC, Spring Security y Spring Data JPA.

## Capas y paquetes

El código de producción está bajo `src/main/java/com/taskflow/`, organizado por responsabilidad:

| Paquete | Responsabilidad |
| --- | --- |
| `com.taskflow.controller` | Adaptar HTTP a llamadas de servicio y devolver respuestas DTO. Por ejemplo, `TaskController` está en `src/main/java/com/taskflow/controller/TaskController.java`. |
| `com.taskflow.service` | Coordinar casos de uso y repositorios. `TaskService` está en `src/main/java/com/taskflow/service/TaskService.java`; `ProjectService`, que también participa al crear tareas, está en `src/main/java/com/taskflow/service/ProjectService.java`. |
| `com.taskflow.repository` | Contratos Spring Data para consultar y guardar entidades. `TaskRepository` está en `src/main/java/com/taskflow/repository/TaskRepository.java`; `ProjectRepository` está en `src/main/java/com/taskflow/repository/ProjectRepository.java`. |
| `com.taskflow.model` | Entidades persistentes y reglas del dominio. `Task` está en `src/main/java/com/taskflow/model/Task.java`; también están `Project`, `User`, `Priority`, `Role` y `TaskStatus`. |
| `com.taskflow.dto` | Contratos de entrada y salida de la API. `TaskRequest` está en `src/main/java/com/taskflow/dto/TaskRequest.java` y `TaskResponse` en `src/main/java/com/taskflow/dto/TaskResponse.java`. |
| `com.taskflow.mapper` | Conversión explícita entre DTOs y entidades. `TaskMapper` está en `src/main/java/com/taskflow/mapper/TaskMapper.java`. |
| `com.taskflow.security` | Validación de JWT y controles de acceso con datos del dominio. Incluye `JwtAuthenticationFilter` (`src/main/java/com/taskflow/security/JwtAuthenticationFilter.java`), `JwtService` (`src/main/java/com/taskflow/security/JwtService.java`) y `ProjectSecurity` (`src/main/java/com/taskflow/security/ProjectSecurity.java`). |
| `com.taskflow.config` | Configuración transversal de la aplicación y seguridad. `SecurityConfig` está en `src/main/java/com/taskflow/config/SecurityConfig.java`. |
| `com.taskflow.advice` | Traducción centralizada de excepciones a respuestas HTTP. `GlobalExceptionHandler` está en `src/main/java/com/taskflow/advice/GlobalExceptionHandler.java`. |
| `com.taskflow.exception` | Excepciones de dominio y de recursos no encontrados, como `ProjectNotFoundException` y `TaskValidationException`. |

El punto de entrada es `TaskflowApiApplication`, en `src/main/java/com/taskflow/TaskflowApiApplication.java`. El recorrido habitual es controlador → servicio → repositorio → persistencia; las entidades no se devuelven directamente desde los controladores, sino que se convierten a DTOs.

## Recorrido de `POST /projects/{projectId}/tasks`

1. **Seguridad de la petición.** Antes de llegar al controlador, la cadena configurada por `SecurityConfig` aplica la regla general de autenticación a esta ruta. `JwtAuthenticationFilter` busca `Authorization: Bearer <token>`. Si hay token, `JwtService` comprueba la firma y vigencia; el usuario se carga mediante `JpaUserDetailsService` y `UserRepository`, y una autenticación válida se coloca en el contexto de seguridad. Sin token, la petición sigue como anónima y la cadena la rechaza con `401`.
2. **Validación HTTP.** `TaskController.createTask` recibe `projectId` de la ruta y un `TaskRequest` JSON con `@Valid`. Las restricciones de forma del DTO, como título no vacío y longitud entre 3 y 120, y prioridad obligatoria, se validan antes de ejecutar el método. Si fallan, `GlobalExceptionHandler` convierte el resultado en `400`.
3. **Comprobación del proyecto.** El controlador consulta `ProjectService.buscarPorId(projectId)`, que delega en `ProjectRepository`. Si no existe, se lanza `ProjectNotFoundException` y `GlobalExceptionHandler` responde `404`. El identificador del proyecto proviene de la ruta, no del cuerpo JSON.
4. **Creación del dominio.** El controlador llama a `TaskService.crear(request, projectId)`. El servicio delega la conversión a `TaskMapper.aEntidadNueva`, que invoca `Task.crear`. La entidad valida las invariantes del título y del proyecto, rechaza una fecha límite pasada al crear, y establece el estado inicial `TODO`.
5. **Persistencia.** `TaskService` pasa la nueva entidad a `TaskRepository.save`. Spring Data JPA implementa el repositorio y Hibernate escribe la fila de `Task` en la tabla `tasks`; la base de datos genera el identificador. `Task` mapea `projectId` a `project_id` y almacena los enums como texto.
6. **Respuesta.** Con la entidad guardada, el controlador construye `Location: /tasks/{id}` y usa `TaskMapper.aResponse` para producir el DTO. La respuesta es `201 Created` con el `TaskResponse` en el cuerpo.

Las reglas de forma de entrada pertenecen a `TaskRequest`; las invariantes y el comportamiento del dominio pertenecen principalmente a `Task`. Los servicios coordinan el caso de uso y las dependencias, pero no duplican las reglas de la entidad. Las excepciones del dominio se traducen a códigos HTTP en `GlobalExceptionHandler`.

## Reglas de negocio

`Task` concentra las reglas propias de una tarea: título obligatorio de 3 a 120 caracteres, proyecto obligatorio, creación en estado `TODO`, fecha límite no pasada al crear y prohibición de cambiar a `DONE` sin responsable. `Task.crear` representa la creación de negocio; el constructor de rehidratación permite reconstruir tareas ya existentes, incluidas las vencidas.

`TaskService` orquesta los casos de uso. Por ejemplo, al cambiar el estado captura la excepción de validación que produce `Task.setStatus` y la traduce a `TaskStateException`; esa excepción se convierte en `422` por `GlobalExceptionHandler`. La validación Bean Validation del DTO protege la frontera HTTP, pero no sustituye las invariantes del modelo.

## Seguridad con JWT

`SecurityConfig` define una cadena sin estado (`STATELESS`), incorpora `JwtAuthenticationFilter` antes del filtro de autenticación de usuario y contraseña, y exige autenticación para las rutas que no estén expresamente permitidas. Las rutas `/auth/**`, `/info`, Swagger, la consola H2 y los recursos estáticos son públicos.

El inicio de sesión pasa por `AuthService` y el `AuthenticationManager`. `JpaUserDetailsService` obtiene de la base de datos el usuario y su rol; `SecurityConfig` configura BCrypt para validar contraseñas. Si las credenciales son correctas, `JwtService` emite un token firmado con el nombre de usuario como sujeto y una fecha de expiración. El cliente lo envía en la cabecera `Authorization` en las solicitudes protegidas.

En cada petición, `JwtAuthenticationFilter` verifica el token y carga los datos y autoridades actuales del usuario. Un token inválido o expirado produce `401`; una petición válida pero sin autorización produce `403`. Por ejemplo, el borrado de proyectos aplica además una comprobación de propietario o administrador en `ProjectController`, mediante `@PreAuthorize` y `ProjectSecurity`. La autorización por propietario no se aplica al `POST` de tareas descrito arriba.

## Organización de los tests

Los tests están bajo `src/test/java/com/taskflow/`, separados según la capa que prueban:

- **`unit`**: pruebas rápidas sin contexto Spring. `TaskValidationTest` verifica reglas del modelo; `TaskServiceTest` prueba la orquestación con Mockito y un repositorio simulado.
- **`slice`**: pruebas enfocadas en una capa Spring. `TaskControllerTest` usa `@WebMvcTest` y servicios simulados para comprobar HTTP, validación y respuestas; `TaskRepositoryTest` usa `@DataJpaTest` y H2 para probar mapeo y consultas JPA.
- **`integration`**: pruebas con el contexto completo, seguridad y persistencia. Incluye `SecurityRulesTest`, `AuthControllerTest` y `FlujoCompletoE2ETest`, entre otras.

La suite normal se ejecuta con `mvn -q test`. `TaskRepositoryPostgresIT` es una prueba de integración contra PostgreSQL con Testcontainers y requiere Docker; está excluida de la ejecución normal y se habilita mediante el perfil de Maven asociado a `-Ddocker.tests=true`.
La validación de fechas límite al crear vive en `Task.crear` (`src/main/java/com/taskflow/model/Task.java`).
