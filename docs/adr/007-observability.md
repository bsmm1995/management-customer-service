# ADR 007 · Actuator y OpenTelemetry

**Estado** Aceptado

## Contexto

Quien opera el servicio necesita saber si está listo, cómo rinde y qué pasó con una solicitud. Los tableros y los colectores pertenecen a la plataforma corporativa, no a este repositorio.

## Decisión

- Actuator expone `health`, `info`, `metrics` y `prometheus` sin token, porque los recolectores y las sondas no tienen una cuenta. `health` oculta sus detalles. `liquibase` describe el esquema, así que exige el token de un administrador.
- El proxy web no publica Actuator. Compose lo expone solo en la dirección local. En un ambiente compartido, su puerto se debe restringir a la red de monitoreo.
- Micrometer registra métricas y trazas y las exporta por OTLP. `OTEL_EXPORT_ENABLED` activa la exportación y `OTEL_ENDPOINT` nombra el colector. La exportación está apagada por defecto.
- Toda respuesta lleva `X-Request-Id`, y su cuerpo repite el valor en `meta.requestId`. Cada línea de registro de la solicitud lo muestra junto con el identificador de la traza.
- Una línea cierra cada solicitud con su método, plantilla de ruta, estado, código de error y duración. La ruta real se omite porque puede llevar datos personales.
- El correo no afecta a `health`, porque una caída solo retrasa la recuperación de contraseñas.

## Consecuencias y verificación

Con carga real conviene bajar `TRACE_SAMPLING`. Abre `/actuator/metrics` sin token y espera 200, y `/actuator/liquibase` y espera 401. Provoca un error, copia `meta.requestId` y búscalo en `docker compose logs backend`.
