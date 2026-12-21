# ADR 004 · Autenticación centralizada y sesiones revocables

**Estado** Aceptada

## Contexto

La prueba exige inicio de sesión, recuperación de contraseña, rutas protegidas, menú por rol e indicadores de sesión. El interceptor con JWT figura como opcional en la página 5. El [contrato de la API](../openapi.yaml) adopta Bearer JWT. Un administrador debe poder bloquear una cuenta antes de que caduque su token.

## Decisión

Centralizar la autenticación en [Spring Security](../../Backend/src/main/java/com/managementcustomerservice/configuration/SecurityConfiguration.java). La API admite acceso público al inicio de sesión, solicitud y consumo de recuperación, registro y recursos de documentación. El resto de las operaciones de negocio requiere autenticación.

1. [Accounts](../../Backend/src/main/java/com/managementcustomerservice/identity/application/Accounts.java) comprueba la contraseña con PBKDF2, crea una sesión en PostgreSQL y firma un JWT HS256 de 30 minutos. El identificador de sesión viaja en `jti`. La clave se suministra mediante `JWT_KEY`.
2. Angular conserva el token en memoria y lo envía en la cabecera `Authorization` de la API. El menú y las rutas protegidas orientan al usuario. Los permisos se verifican también al invocar directamente la API.
3. Spring valida firma, emisor y vigencia. Comprueba que la sesión sigue vigente, pertenece al usuario y coincide con su rol actual y que la cuenta está activa y sin baja lógica.
4. Los casos de uso verifican los roles mediante [Actor](../../Backend/src/main/java/com/managementcustomerservice/shared/adapter/Actor.java) y deben restringir el acceso al recurso solicitado. Por ejemplo, un gestor puede proponer un usuario, pero solo un administrador puede aprobarlo.
5. Cerrar sesión elimina la sesión actual. El restablecimiento de contraseña invalida las sesiones de la cuenta. Una sesión vigente indica que las credenciales siguen habilitadas, sin demostrar actividad reciente del usuario.

## Alternativas y consecuencias

Validar únicamente la firma y la expiración dejaría una ventana de acceso tras revocar una sesión. Consultar PostgreSQL en cada petición protegida añade latencia y dependencia de su disponibilidad. Spring prescinde de la sesión HTTP del contenedor y conserva el estado de revocación en la base de datos.

Con una única API, un gateway adicional duplicaría parte de la configuración y agregaría otro componente operativo. Revisar esta decisión si aparecen servicios desplegados de forma independiente o se exige inicio de sesión corporativo. En ese caso evaluar por separado el enrutamiento y el proveedor de identidad. Mantener la autorización de cada recurso en el servicio responsable.

## Comprobación

Reutilizar un token después de cerrar sesión, bloquear la cuenta o restablecer la contraseña debe producir 401. Un gestor autenticado que intente aprobar un usuario debe recibir 403. Comprobar además que un cliente no pueda leer turnos de otro cambiando el identificador.
