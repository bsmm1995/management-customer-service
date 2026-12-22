# ADR 002 · Contrato HTTP compartido

**Estado** Aceptado

## Contexto

El ejercicio exige respuestas consistentes, documentación en Swagger y una colección de Postman. Escribir a mano los tipos de Java y TypeScript permitiría que se separen con el tiempo.

## Decisión

Definir primero en [OpenAPI](../openapi.yaml) las rutas, operaciones, esquemas, límites y seguridad. Las [tareas de Gradle](../../Backend/build.gradle.kts) generan las interfaces y los modelos de Spring y el cliente de Angular. Los controladores implementan las interfaces generadas, que llevan las reglas de Bean Validation del contrato. Se rechazan las propiedades desconocidas. Cada operación nombra los roles que pueden ejecutarla. La [colección de Postman](../../postman/customer-service.postman_collection.json) se actualiza cuando cambian las operaciones.

Todo cuerpo de respuesta tiene `meta` con el identificador de la solicitud y la hora. Las respuestas exitosas agregan `data` y las fallidas agregan `error`. Los miembros de `error` siguen el RFC 9457. El tipo de contenido es `application/json`, porque `application/problem+json` exige esos miembros en la raíz. Los fallos de Spring Security, Tomcat y nginx usan el mismo sobre.

Derivar el contrato de anotaciones de Java haría que el frontend espere cambios en los controladores para obtener las nuevas firmas.

## Consecuencias y verificación

Un cambio en el contrato puede romper ambos proyectos, y ese es el objetivo: el compilador lo encuentra. Desde la raíz del repositorio, regenera y compila con `./gradlew :Backend:openApiGenerate :Backend:angularClient :Backend:compileJava`. Con las dependencias del frontend instaladas, ejecuta `npm run check`.

Compilar no demuestra que el cuerpo de una respuesta cumpla el contrato, así que las pruebas HTTP los comparan.
