# Decisiones sobre el ejercicio

El ejercicio deja algunos puntos abiertos. Esta página registra cómo se interpretó cada uno, qué se agregó y por qué, para que cada parte de la entrega tenga una razón. Las [decisiones de arquitectura](adr/README.md) cubren el diseño técnico.

## Alcance de la entrega

Este proyecto es una prueba técnica. No está desplegado en ningún ambiente, no atiende usuarios reales y sus datos son de ejemplo. Se ejecuta con Docker Compose en el computador de quien lo revisa, y todos los puertos se publican solo en `127.0.0.1`.

Ese alcance justifica las simplificaciones de infraestructura que se explican en [Seguridad](#seguridad). No se usó para omitir controles del código: la validación, los permisos y el manejo de contraseñas y sesiones están implementados.

## Cómo se interpretó cada punto abierto

| Ejercicio | Decisión | Razón |
| --- | --- | --- |
| Página 3: la dirección y su referencia tienen de 20 a 100 caracteres | Se mantienen ambos límites como están escritos | Una referencia más corta, como el nombre de un parque, sería más cómoda. Se evaluó un mínimo de 5 y se descartó porque el ejercicio indica el límite de forma explícita. |
| Página 3: el usuario tiene de 8 a 20 letras y números, sin caracteres especiales | No se acepta un correo como nombre de usuario | El correo es un campo aparte y sirve para recuperar la contraseña. El formulario explica la diferencia. |
| Página 4: carga masiva desde un archivo de Excel (.xlsx o .csv) | Se aceptan los dos formatos | El texto permite elegir uno, pero quien lo pruebe puede intentar con cualquiera. El formato antiguo `.xls` no se menciona y se rechaza. |
| Página 3: identificación de 10 a 13 dígitos | Solo se validan la longitud y los dígitos | El ejercicio no pide comprobar el dígito verificador, así que se pueden usar números de prueba. |
| Página 3: un turno tiene dos letras y cuatro números | La numeración se reinicia cada día y termina en 9999 con `DAILY_TICKETS_EXHAUSTED` | Un quinto dígito rompería el formato pedido. |
| Página 3: la descripción del turno depende de su tipo, por ejemplo `PS0001` | El campo se llama `code`. Los prefijos son `CS` para contratación, `PS` para pago, `CP` para cambio de plan, `CM` para cambio de forma de pago y `CA` para cancelación | Son las cinco operaciones de la página 2. "Atención al cliente" (`AC`) aparece solo como ejemplo y no nombra ninguna operación. |
| Página 3: CRUD de turnos | Un turno se actualiza al asignarlo, iniciarlo y completarlo. Su tipo no se puede editar | El código depende del tipo. Un turno equivocado se cancela y se emite otro. |
| Página 2: los cajeros registran clientes | El cajero registra los siete campos del cliente, sin usuario ni contraseña | El ejercicio no incluye credenciales entre ellos, y un cajero no debería conocer la contraseña de un cliente. Estos clientes se atienden en ventanilla y no tienen acceso web. |
| Página 3: implementar Swagger | Swagger UI carga `docs/openapi.yaml`, escrito antes que el código | El mismo archivo genera las interfaces de Spring y el cliente de Angular, así que la documentación no puede describir otra API. Generarlo desde anotaciones convertiría al código en la fuente. |
| Página 3: usar al menos una función almacenada | `next_ticket` numera los turnos y `audit_change` llena las columnas de auditoría. Liquibase crea ambas cuando arranca el backend | Numerar en la base de datos sigue siendo correcto con solicitudes simultáneas. |
| Página 5: Postman con el CRUD de cada tabla | Se incluyen todas las operaciones de la API. Los pagos se registran y se anulan, pero no se editan | Editar un valor ocultaría lo que se cobró. El menú, las sesiones, los contadores y las recuperaciones de contraseña no tienen mantenimiento porque los administra la aplicación. |
| Página 2: el cajero registra pagos, sin más reglas | Un pago cubre uno o más meses completos del precio acordado en el contrato | Sin esta regla, cualquier valor cerraría un turno. |

## Estados, tipos y roles sin tablas propias

El esquema de ejemplo tiene las tablas `userstatus`, `statuscontract`, `attentionstatus`, `attentiontype` y `rol`. El ejercicio permite cambiarlo, y una pregunta decidió cada caso: ¿puede un administrador agregar un valor sin cambiar el código?

| Valores | Almacenamiento | Razón |
| --- | --- | --- |
| Formas de pago | Tabla `methods` | El administrador las crea desde la consola y ninguna regla depende de una en particular. |
| Roles, estados de cuenta, turno y contrato, y tipos de turno | Enum de Java y una columna con `CHECK` | Cada valor tiene reglas en el código. Una fila nueva no haría nada hasta que alguien programe su comportamiento. |

Se descartó una sola tabla de catálogo para todos. Una clave foránea simple hacia ella aceptaría un estado de turno en un contrato, y ataría los módulos de identidad, turnos y facturación a la misma tabla.

El costo es que un estado nuevo necesita una migración y un despliegue. Si los permisos llegan a ser configurables, los roles deberían pasar a su propia tabla.

La tabla `device` pasó a ser el texto `equipment` de cada plan, porque el ejercicio presenta los equipos como información del servicio y nada más se refiere a ellos. `turn` y `attention` pasaron a ser `tickets`, porque cada turno se atiende una sola vez. Los pagos pertenecen a un contrato y no a un cliente, así que un cliente con varios contratos sabe cuál pagó.

## Lo que se agregó sin que se pidiera

| Agregado | Razón |
| --- | --- |
| Precio acordado guardado en cada contrato | Sin él, editar un plan cambiaría lo que firmaron los clientes actuales. |
| Correo del cliente copiado a su cuenta de acceso | Sin esto, una dirección corregida nunca recibiría el enlace de recuperación. |
| Contenedor de Mailpit | Recuperar la contraseña necesita un buzón, y este funciona sin una cuenta externa. |
| Tres cajas, tres planes y tres formas de pago al crear la base | Sin un plan y una forma de pago no se puede contratar. El administrador puede editarlos o darlos de baja. |
| Archivos de ejemplo para la carga masiva en `docs/samples` | Permiten probar la importación sin preparar un archivo. Son documentación y la aplicación no los usa. |
| Límite de solicitudes y bloqueo temporal tras cinco fallos | Frenan los intentos de adivinar contraseñas en un inicio de sesión público. |

## Seguridad

### Lo que está implementado

- **Inyección SQL:** los valores que escribe el usuario siempre viajan como parámetros. Ninguna consulta los concatena.
- **Inyección de scripts:** Angular escapa los textos, y la política de seguridad de contenido de nginx solo permite scripts del mismo origen.
- **Permisos:** la API comprueba el rol en cada operación restringida. Un cliente solo ve sus propios turnos.
- **Entradas y salidas:** el contrato valida los campos y rechaza los desconocidos. MapStruct hace fallar la compilación si un campo de destino queda sin asignar.
- **Contraseñas y sesiones:** las contraseñas se guardan con PBKDF2, y las sesiones vencen a los 30 minutos y se pueden revocar. El JWT vive en memoria y una cookie `HttpOnly` recupera la sesión al recargar la página. El [ADR 004](adr/004-authentication.md#recargar-la-página-sin-perder-la-sesión) explica por qué.

### OAuth 2.0

El ejercicio pide inicio de sesión y menciona JWT como opcional. No pide OAuth. La aplicación usa autenticación propia con JWT y sesiones revocables. Spring valida los tokens Bearer con su módulo de servidor de recursos de OAuth 2.0, pero no hay un servidor de autorización, ni Authorization Code con PKCE, ni OpenID Connect.

Un proveedor de identidad como Keycloak agregaría otro servicio sin aportar nada a una sola aplicación con sus propios usuarios. Tendría sentido con inicio de sesión único o con aplicaciones de terceros.

### Lo que se simplificó por ser una prueba técnica

Son riesgos conocidos y aceptados dentro del [alcance](#alcance-de-la-entrega). La última columna indica qué habría que hacer antes de desplegar la aplicación.

| Simplificación | Por qué se acepta aquí | Antes de un despliegue real |
| --- | --- | --- |
| La aplicación usa el usuario que crea la imagen de PostgreSQL, que es superusuario | La base solo contiene datos de ejemplo y Compose no publica su puerto. Un solo usuario mantiene simple el arranque. | Un rol para las migraciones y otro para la aplicación, sin privilegios de superusuario. |
| No hay HTTPS | El tráfico no sale del computador, y un certificado local obligaría al revisor a aceptarlo. | TLS en el proxy de entrada, la cabecera HSTS y `PUBLIC_URL` con `https`, que marca la cookie de sesión como `Secure`. |
| El correo se envía sin autenticación ni TLS | Mailpit captura los mensajes y no los entrega a nadie. | Un servidor SMTP con credenciales y STARTTLS obligatorio. |
| `.env.example` trae credenciales que funcionan | Permiten revisar la aplicación sin configurarla. El archivo advierte que son públicas. | Secretos propios de cada ambiente, guardados en un gestor de secretos. |
| El backend y el frontend se ejecutan sin root, pero Compose no limita sus capacidades, su memoria ni la escritura en disco | No comparten el equipo con otras cargas de producción. | Sistema de archivos de solo lectura, sin capacidades y con límites de recursos. |
| El cajero puede cambiar el correo de un cliente, y ese correo recibe el enlace de recuperación | Corregir datos es parte de su trabajo. El cambio cierra las sesiones del cliente y registra quién lo hizo. | Avisar al correo anterior y confirmar el nuevo. |
| Cinco intentos fallidos bloquean la cuenta diez minutos, también para su dueño | Es una protección simple y el bloqueo termina solo. | Combinar la cuenta y la dirección de origen, o pedir un segundo factor. |
| El análisis automático de dependencias cubre solo npm | La [evidencia de Snyk](security.md) indica ese límite. | Analizar también Gradle y las imágenes en cada cambio. |

## Lo que se evaluó y se dejó fuera

Se evaluaron y se dejaron fuera el consentimiento de privacidad, una tabla con el historial de cambios, el cambio obligatorio de contraseña para el personal nuevo y la comprobación de la identificación. Son razonables en producción, pero el ejercicio no los pide y hacían la solución más difícil de explicar.
