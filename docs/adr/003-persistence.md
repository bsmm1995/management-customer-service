# ADR 003 · Persistencia y concurrencia en PostgreSQL

**Estado** Aceptada

## Contexto

Dos operadores pueden pedir un turno del mismo tipo al mismo tiempo. También pueden intentar iniciar atenciones en una misma caja. Calcular el siguiente número leyendo el máximo existente permite que dos transacciones elijan el mismo valor.

## Decisión

Versionar el esquema con Flyway. Usar JPA para el ciclo de vida de clientes y JDBC para operaciones SQL que necesitan control explícito sobre las filas afectadas. Ambos participan en la transacción del caso de uso sobre la misma base.

- [V001](../../Backend/src/main/resources/db/migration/V001__counter_operations.sql) define `next_ticket`. La función inserta o incrementa un contador por prefijo y fecha de negocio y devuelve el código en la misma operación. El día se calcula en `America/Guayaquil`.
- [V002](../../Backend/src/main/resources/db/migration/V002__active_work_and_history_indexes.sql) limita a una atención en curso por caja y a una por cajero mediante índices únicos parciales. Los turnos eliminados lógicamente quedan fuera de esa restricción.

## Consecuencias y comprobación

Las solicitudes del mismo prefijo y día compiten por una fila. La solución depende de PostgreSQL y funciona aunque haya varias instancias de la API. Un bloqueo en memoria solo coordinaría una instancia.

Verificar con dos transacciones independientes en PostgreSQL que dos altas concurrentes reciben códigos distintos y que solo una atención puede iniciarse en la misma caja. Repetir con un cajero y dos cajas. Tras finalizar la primera atención debe poder iniciarse otra.
