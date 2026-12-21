# management-customer-service

Monorepo sin dominio de negocio. Cada servicio tiene su propio arranque y el frontend comienza con una ruta vacía.

## Desarrollo local

Usa JDK 25 y Node.js 26.15.1 con npm 11. El wrapper instala Gradle 9.9.3.
Ejecuta desde la raíz en PowerShell. En Linux y macOS sustituye `.\gradlew.bat` por `./gradlew` y `npm.cmd` por `npm`.

```powershell
npm.cmd ci
npm.cmd run check
.\gradlew.bat build
```

En dos terminales independientes ejecuta estos comandos.

```powershell
.\gradlew.bat :services:management-customer-service:bootRun
```

```powershell
npm.cmd start
```

- [Angular](http://localhost:4200) muestra una página vacía. PrimeNG 22 usa el tema Aura.
- [Spring Boot](http://127.0.0.1:8080/actuator/health) devuelve únicamente el estado. Las demás rutas quedan denegadas.

## Estructura

- `apps/web` usa Angular 22 standalone, TypeScript estricto y Vitest. Añade las futuras funcionalidades bajo `src/app/features` con carga diferida.
- `services/management-customer-service` usa Spring Boot 4.2.1 con WebFlux y Reactor Netty. Su BOM coordina las versiones.
- `domain` solo depende del JDK. `application` contiene casos de uso y puertos de entrada y salida. ArchUnit verifica ambas fronteras.
- `adapter/inbound` recibe solicitudes y `adapter/outbound` implementa los puertos de salida. `configuration` conecta las piezas.

Para crear un servicio copia la plantilla sin incluir archivos de compilación, cambia el paquete, el nombre de aplicación y el puerto local, y registra el módulo en `settings.gradle.kts`. Mantén cada dominio independiente.

## Seguridad

El filtro genera un identificador por solicitud y lo devuelve en `X-Request-Id`. Antes de enviar la respuesta registra solo ese identificador, el estado HTTP y el tiempo transcurrido. No agrega rutas, parámetros, cuerpos ni mensajes de excepción.

`GlobalErrorHandler` y Spring Security comparten el record `ErrorDto` con los campos `status`, `code`, `message` y `requestId`. Los fallos inesperados reciben un 500 genérico. Los futuros adaptadores deben validar y mapear sus DTO explícitamente sin exponer entidades.

Objetivo inicial OWASP ASVS L2, pendiente de evaluación cuando existan datos y usuarios.
El navegador y el servicio local aún no intercambian datos de negocio.

| Amenaza | Activo | Control | Pendiente |
| --- | --- | --- | --- |
| Acceso indebido | API | Denegación por defecto y prueba HTTP | Definir identidad y permisos por recurso |
| Divulgación | Diagnóstico | Loopback y estado mínimo | Revisar exposición antes de publicar |
| Manipulación | Dependencias | Lockfile npm, checksum de Gradle, Dependabot y auditoría npm | Evaluar dependencias transitivas JVM |

GitHub Actions compila y prueba ambas aplicaciones sin desplegar. Antes de exponerlas define TLS, CSP, gestión de secretos y límites de tráfico según el entorno.
