# Decisiones de arquitectura

Cada registro explica una decisión vigente para la prueba técnica. El estado «Aceptada» describe el diseño adoptado. La cobertura funcional se comprueba por separado.

| ADR | Decisión | Motivo principal |
| --- | --- | --- |
| [001](001-architecture.md) | Backend modular con Spring MVC | Mantener una frontera transaccional para el registro |
| [002](002-contract.md) | OpenAPI como contrato común | Coordinar Spring, Angular y Postman |
| [003](003-persistence.md) | PostgreSQL con JPA, JDBC y Flyway | Evitar números duplicados y atención simultánea |
| [004](004-authentication.md) | Spring Security con JWT y sesiones revocables | Controlar identidad y permisos desde la API |

Cuando cambie una decisión, añadir un ADR que explique el motivo y enlazar ambos registros. Conservar el anterior como «Sustituido» para poder reconstruir el contexto.
