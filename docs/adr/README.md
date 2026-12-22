# Decisiones de arquitectura

Por qué la aplicación está construida así. Las decisiones sobre el ejercicio y su alcance están en [decisions.md](../decisions.md).

| ADR | Decisión | Razón principal |
| --- | --- | --- |
| [001](001-architecture.md) | Backend hexagonal modular con Spring MVC | Mantener las reglas independientes y el registro en una sola transacción |
| [002](002-contract.md) | Contrato OpenAPI compartido | Coordinar Spring, Angular y Postman |
| [003](003-persistence.md) | PostgreSQL con JPA, SQL y Liquibase | Evitar números duplicados y atenciones simultáneas en una caja |
| [004](004-authentication.md) | Spring Security con JWT y sesiones revocables | Exigir identidad y permisos en la API |
| [005](005-workflows.md) | Ciclo de vida del turno e historial de contratos | Cerrar cada operación de forma atómica y conservar los acuerdos anteriores |
| [006](006-client.md) | Estructura de Angular, formularios y lenguaje visual | Compartir formularios y listas, y mantener separada cada área |
| [007](007-observability.md) | Actuator y OpenTelemetry | Seguir una solicitud por métricas, trazas y registros |
