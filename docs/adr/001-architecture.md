# ADR 001 · Un backend modular con Spring MVC

**Estado** Aceptada

## Contexto

El alta pública crea una cuenta, un cliente y un turno de suscripción. Una falla al emitir el turno debe deshacer el alta completa. La prueba exige JPA o Hibernate y pide entregar backend y frontend en contenedores.

## Decisión

Desplegar Angular y una API Spring Boot por separado. Organizar el backend por capacidades de negocio, con identidad, clientes, turnos y facturación dentro del mismo proceso. Los controladores adaptan HTTP y los servicios de aplicación delimitan las transacciones. Reservar el código compartido para funciones como identidad del solicitante, paginación y errores.

Usar Spring MVC porque JPA y JDBC realizan llamadas bloqueantes. Con WebFlux habría que aislar esas llamadas de los hilos que procesan eventos. Separar cada capacidad en un microservicio exigiría además coordinar fallos entre procesos.

## Consecuencias y comprobación

El backend se publica y escala como una unidad. Compartir base de datos permite transacciones locales, aunque facilita dependencias entre módulos. [Customers.register](../../Backend/src/main/java/com/managementcustomerservice/customer/Customers.java) llama a identidad y escribe directamente en turnos. Antes de extraer ese módulo, encapsular la emisión del turno y definir cómo compensar un alta incompleta.

Para verificar la atomicidad, provocar un conflicto de identificación durante el registro y comprobar que tampoco queda una cuenta nueva ni un turno adicional.
