# ADR 003 · Persistencia y concurrencia en PostgreSQL

**Estado** Aceptado

## Contexto

Dos operadores pueden pedir a la vez el mismo tipo de turno o intentar iniciar una atención en la misma caja. Leer el máximo actual para calcular el siguiente número permitiría que dos transacciones elijan el mismo valor.

## Decisión

Versionar el esquema con [changesets de Liquibase](../../Backend/src/main/resources/db/changelog). Hibernate solo lo valida. Usar JPA para los agregados, con bloqueos de fila cuando una regla depende del estado actual. Usar SQL para las listas con uniones, los reportes agregados y la numeración de turnos. Ambos participan en la misma transacción.

- Toda tabla con identidad propia usa una clave primaria `uuid`. Los identificadores de la versión 7 empiezan con la hora de creación, así que los índices crecen al final y ordenar por identificador muestra primero los registros más recientes. Hibernate los genera, y `uuidv7()` cubre las filas insertadas con SQL. Las sesiones usan identificadores aleatorios porque el token los lleva.
- Los contratos y los pagos también tienen un `number` secuencial, porque las personas lo leen y buscan por él. Nunca identifica un registro en la API.
- Las [funciones y triggers](../../Backend/src/main/resources/db/changelog/002-functions-and-triggers.sql) definen `next_ticket`. Inserta o incrementa un contador por prefijo y fecha, y devuelve el código en una sola sentencia. El día sigue la zona `America/Guayaquil`.
- Los [índices](../../Backend/src/main/resources/db/changelog/003-indexes.sql) únicos parciales limitan cada caja y cada cajero a un turno en atención. Los turnos con borrado lógico se excluyen.

## Consecuencias y verificación

Los identificadores no se pueden adivinar contando, pero la versión 7 revela cuándo se creó un registro. Los permisos nunca dependen de que un identificador sea secreto. La función nativa `uuidv7()` necesita PostgreSQL 18 o posterior.

Las solicitudes del mismo prefijo y día compiten por una fila. Esto depende de PostgreSQL y coordina varias instancias de la API. Un bloqueo en memoria cubriría una sola instancia.

[PostgresIntegrationTest](../../Backend/src/test/java/com/managementcustomerservice/integration/PostgresIntegrationTest.java) pide turnos desde varias transacciones a la vez y comprueba que ningún código se repita.
