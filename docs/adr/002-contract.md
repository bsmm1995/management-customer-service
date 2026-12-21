# ADR 002 · Contrato HTTP compartido

**Estado** Aceptada

## Contexto

La prueba pide respuestas uniformes, documentación Swagger y una colección Postman. Mantener las firmas manualmente en Java y TypeScript permite que cambien de forma independiente.

## Decisión

Definir primero rutas, operaciones, esquemas y seguridad en [OpenAPI](../openapi.yaml). Las tareas de [Gradle](../../Backend/build.gradle.kts) generan las interfaces y modelos de Spring y el cliente Angular. Los controladores implementan las interfaces. Actualizar la [colección Postman](../../postman/customer-service.postman_collection.json) al cambiar las operaciones.

Una alternativa sería deducir el contrato de anotaciones Java. Eso obligaría al frontend a esperar la implementación de los controladores para disponer de las nuevas firmas.

## Consecuencias y comprobación

Los cambios del contrato pueden afectar a ambos proyectos. Evitar correcciones manuales en código generado. Desde la raíz, regenerar y compilar con `./gradlew :Backend:openApiGenerate :Backend:angularClient :Backend:compileJava` y ejecutar `npm run check` con las dependencias instaladas.

La compilación no verifica el contenido real de cada respuesta. Contrastar en pruebas HTTP los campos, códigos de estado y el identificador de solicitud con el contrato. En particular, distinguir un 401 por credenciales inválidas de un 403 por permisos insuficientes.
