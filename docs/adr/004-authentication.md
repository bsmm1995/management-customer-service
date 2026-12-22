# ADR 004 · Autenticación central y sesiones revocables

**Estado** Aceptado

## Contexto

El ejercicio exige inicio de sesión, recuperación de contraseña, rutas protegidas, navegación por rol e indicadores de sesión. La página 5 describe el interceptor de JWT como opcional. El [contrato de la API](../openapi.yaml) usa JWT Bearer. Los administradores deben poder bloquear una cuenta antes de que venza su token.

## Decisión

Centralizar la autenticación en [Spring Security](../../Backend/src/main/java/com/managementcustomerservice/shared/infrastructure/config/SecurityConfig.java). Permitir acceso público al inicio de sesión, la solicitud y confirmación de recuperación de contraseña, el registro y la documentación. Exigir autenticación en todas las demás operaciones de negocio.

1. [AuthenticationService](../../Backend/src/main/java/com/managementcustomerservice/identity/application/service/AuthenticationService.java) comprueba la contraseña con PBKDF2, crea una sesión en PostgreSQL y firma un JWT HS256 de 30 minutos. El identificador de la sesión viaja en `jti`. La clave se entrega en `JWT_KEY`.
2. Angular guarda el token en memoria, nunca en `localStorage` ni en `sessionStorage`, y un [interceptor](../../Frontend/src/app/core/session/session.interceptor.ts) lo agrega a cada llamada a la API. Los menús y los guards de rutas guían la navegación. Las llamadas directas a la API pasan por la autorización del servidor.
3. Spring comprueba la firma, el emisor y la vigencia del token. Verifica que la sesión siga vigente y pertenezca al usuario, que el rol coincida con el actual y que la cuenta esté activa y no tenga borrado lógico.
4. Los casos de uso comprueban los roles con [CurrentUserPort](../../Backend/src/main/java/com/managementcustomerservice/shared/application/port/out/CurrentUserPort.java) y deben controlar el acceso a cada recurso. Un gestor puede proponer una cuenta, pero solo un administrador puede aprobarla.
5. Cerrar sesión elimina la sesión actual y su cookie. Restablecer la contraseña invalida todas las sesiones de esa cuenta. Una sesión vigente no demuestra actividad reciente del usuario.
6. [RequestLimitFilter](../../Backend/src/main/java/com/managementcustomerservice/shared/infrastructure/adapter/in/rest/filter/RequestLimitFilter.java) limita cada cuerpo a 64 KB y cada operación pública a 20 intentos por minuto desde cada dirección. Los fallos repetidos también bloquean la cuenta por un tiempo.
7. `health`, `info`, `metrics` y `prometheus` de Actuator no necesitan token. `liquibase` exige un administrador. nginx no publica ninguno.

### Recargar la página sin perder la sesión

Recargar vacía la memoria del navegador y con ella el token. Para recuperarlo sin guardarlo donde un script pueda leerlo:

1. Al iniciar sesión, el servidor genera un secreto aleatorio de 256 bits. Lo entrega en la cookie `session` y guarda en PostgreSQL solo su huella SHA-256.
2. Después de una recarga, el guard de Angular llama a `POST /api/v1/auth/refresh`. El navegador adjunta la cookie y el servidor emite otro JWT para la misma sesión.
3. El nuevo token vence junto con la sesión, 30 minutos después del inicio. Recargar no la extiende.

[SessionCookie](../../Backend/src/main/java/com/managementcustomerservice/identity/infrastructure/adapter/in/rest/cookie/SessionCookie.java) define los atributos de la cookie:

| Atributo | Riesgo que reduce |
| --- | --- |
| `HttpOnly` | Un script inyectado no puede leer el secreto. |
| `SameSite=Strict` | Otro sitio no puede hacer que el navegador la envíe (CSRF). |
| `Path=/api/v1/auth/refresh` | Solo viaja a la operación que la necesita. Las demás siguen exigiendo el token Bearer. |
| `Secure` | Se activa cuando `PUBLIC_URL` usa `https`, para que no viaje sin cifrar. |

Cerrar sesión, bloquear la cuenta o cambiar la contraseña elimina la sesión, y la cookie deja de servir.

## Alternativas y consecuencias

Guardar el JWT en `sessionStorage` era más corto, pero lo dejaría al alcance de cualquier script inyectado. `HttpOnly` no impide que ese script use la aplicación mientras la página está abierta, así que la política de seguridad de contenido sigue siendo necesaria.

El secreto no se rota en cada uso. Con rotación, recargar dos veces seguidas podría anular la respuesta que trae el secreto nuevo y cerrar la sesión. Se acepta porque la sesión dura como máximo 30 minutos y se puede revocar. Una sesión más larga necesitaría rotación con detección de reutilización.

Las pestañas de un mismo navegador comparten la cookie. Al recargar, todas toman la última cuenta que inició sesión. Para usar dos cuentas a la vez se necesitan dos perfiles o una ventana privada.

`refresh` no tiene límite de intentos porque un secreto de 256 bits no se puede adivinar, y limitarlo cerraría la sesión a quien recarga mucho.

Comprobar solo la firma y el vencimiento dejaría una ventana de acceso después de una revocación. Los contadores de intentos viven en la memoria de una instancia. Se deben mover a un almacén compartido antes de agregar réplicas.

Consultar PostgreSQL en cada solicitud protegida agrega latencia y una dependencia de disponibilidad. Spring evita las sesiones de servlet y guarda el estado de revocación en la base de datos.

Esto no es una implementación completa de OAuth 2.0. Spring actúa como servidor de recursos, y la propia aplicación emite los tokens. [Decisiones sobre el ejercicio](../decisions.md#oauth-20) explica por qué basta para esta prueba técnica, junto con las [simplificaciones de seguridad](../decisions.md#lo-que-se-simplificó-por-ser-una-prueba-técnica) aceptadas.

Para una sola API, un gateway separado duplicaría configuración y trabajo de operación. La decisión se debe revisar si los servicios se despliegan de forma independiente o si se necesita inicio de sesión único corporativo. El enrutamiento y los proveedores de identidad se evalúan por separado. La autorización de cada recurso permanece en el servicio responsable.

## Verificación

Recargar cualquier sección debe mantenerla abierta. Reutilizar un token después de cerrar sesión, bloquear la cuenta o restablecer la contraseña debe devolver 401. Un gestor autenticado que intente aprobar a un usuario debe recibir 403. Cambiar un identificador no debe revelar los turnos de otro cliente.
