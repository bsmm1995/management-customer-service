# ADR 001 · Backend hexagonal modular con Spring MVC

**Estado** Aceptado

## Contexto

El registro público crea una cuenta, un cliente y un turno de contratación. Si falla la emisión del turno, se debe revertir todo el registro. El ejercicio exige JPA o Hibernate y contenedores separados para el backend y el frontend.

## Decisión

Empaquetar Angular y la API de Spring Boot por separado. Ejecutar el backend como un solo proceso dividido en módulos: `identity`, `customer`, `queue`, `billing` y `reporting`. `shared` contiene lo que necesitan todos.

Cada módulo tiene las mismas tres capas.

| Paquete | Contiene | Puede depender de |
| --- | --- | --- |
| `domain/model`, `domain/exception` | Agregados, objetos de valor, reglas y catálogos de errores | Java y Lombok |
| `application/port/in` | Una interfaz por cada grupo de casos de uso | Dominio |
| `application/port/out` | Interfaces que los casos de uso necesitan del exterior | Dominio |
| `application/service` | Casos de uso privados del paquete | Dominio y puertos |
| `application/dto/command`, `application/dto/query`, `application/dto/view` | Entrada de una operación, criterios de una lectura y modelos de lectura | Dominio |
| `infrastructure/adapter/in/rest/controller` | Controladores que implementan las interfaces generadas de OpenAPI | Puertos de entrada |
| `infrastructure/adapter/in/rest/cookie` | La cookie que recupera la sesión, solo en `identity` | Vistas |
| `infrastructure/adapter/in/rest/mapper` | Mappers de MapStruct entre el contrato y la aplicación | Comandos, vistas y dominio |
| `infrastructure/adapter/out/persistence/adapter` | Implementaciones en JPA y SQL de los puertos de salida | Puertos de salida |
| `infrastructure/adapter/out/persistence/entity` | Entidades JPA | Valores del dominio |
| `infrastructure/adapter/out/persistence/mapper` | Mappers de MapStruct entre las entidades y el dominio | Dominio y vistas |
| `infrastructure/adapter/out/persistence/repository` | Repositorios de Spring Data | Entidades |
| `infrastructure/adapter/out/mail`, `infrastructure/adapter/out/security` | Implementaciones de correo, contraseñas y tokens de los puertos de salida | Puertos de salida |
| `infrastructure/adapter/out/integration` | Adaptadores que atienden un puerto de salida de otro módulo | Ambos módulos |
| `infrastructure/config` | Configuración de Spring y propiedades con tipo | Cualquier capa del módulo |

Un módulo solo tiene las carpetas que necesita. `shared` divide su adaptador HTTP en `error`, `filter`, `response` y `trace`, y su soporte de persistencia en `audit`, `entity` y `query`.

Los agregados del dominio y las entidades JPA son clases separadas. Las entidades, los repositorios y los mappers son públicos porque Java no tiene visibilidad entre paquetes hermanos. Una regla de arquitectura los mantiene dentro de `persistence`, mientras los adaptadores siguen siendo privados del paquete. Se aceptan `@Service` y `@Transactional` de Spring en la capa de aplicación porque un caso de uso es el límite de la transacción.

Los módulos se llaman entre sí por los puertos de entrada. Cuando una llamada cerraría un ciclo, quien llama declara un puerto de salida y el otro módulo lo implementa en `infrastructure/adapter/out/integration`. [ContractStatusAdapter](../../Backend/src/main/java/com/managementcustomerservice/billing/infrastructure/adapter/out/integration/ContractStatusAdapter.java) es un ejemplo.

Los errores del dominio llevan un [tipo](../../Backend/src/main/java/com/managementcustomerservice/shared/domain/exception/ErrorKind.java), como conflicto o no encontrado, y ningún estado HTTP. El [manejador de excepciones](../../Backend/src/main/java/com/managementcustomerservice/shared/infrastructure/adapter/in/rest/error/GlobalExceptionHandler.java) traduce el tipo a un estado HTTP y al sobre de error compartido.

## Alternativas

JPA hace llamadas bloqueantes, que Spring MVC admite directamente con hilos virtuales. WebFlux obligaría a aislar esas llamadas de los hilos del bucle de eventos. Ejecutar cada módulo como un servicio obligaría a coordinar fallos entre procesos.

## Consecuencias y verificación

El backend escala y se entrega como una unidad. Separar entidades y agregados cuesta un mapper por módulo, que MapStruct genera.

[ArchitectureTest](../../Backend/src/test/java/com/managementcustomerservice/ArchitectureTest.java) hace cumplir las capas, la carpeta de cada tipo de clase, los servicios y adaptadores privados del paquete y la ausencia de ciclos. [ErrorCatalogTest](../../Backend/src/test/java/com/managementcustomerservice/shared/domain/exception/ErrorCatalogTest.java) comprueba los códigos de error. Para probarlo a mano, repite una identificación durante el registro y verifica que no quede una cuenta nueva ni un turno adicional.
