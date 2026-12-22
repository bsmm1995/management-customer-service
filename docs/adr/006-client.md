# ADR 006 · Estructura de Angular, formularios y lenguaje visual

**Estado** Aceptado

## Estructura

| Carpeta | Contiene |
| --- | --- |
| [`core`](../../Frontend/src/app/core) | Sesión, guards, interceptor, mensajes de error, tema y navegación |
| [`layout`](../../Frontend/src/app/layout) | Marcos de las páginas públicas y de las que requieren sesión |
| [`shared`](../../Frontend/src/app/shared) | Formularios, listas de registros, etiquetas, formatos y componentes visuales pequeños |
| [`features`](../../Frontend/src/app/features) | Una carpeta por cada área de negocio, cargada bajo demanda |

Cada área guarda sus pantallas con ruta en `pages` y las partes que usan en `components`.

Los servicios y modelos vienen del cliente generado. Los componentes son independientes, usan signals y `OnPush`, y mantienen las solicitudes fuera de las plantillas. Los guards y los menús guían la navegación. La API decide los permisos.

El código, las direcciones, los mensajes de la API y las guías de uso están en inglés. Las decisiones y el texto visible están en español. Los mensajes de error salen del `code` estable de cada problema. El token vive en memoria, y al recargar la página el guard lo recupera con la cookie que describe el [ADR 004](004-authentication.md#recargar-la-página-sin-perder-la-sesión).

## Formularios

Cada formulario declara [campos](../../Frontend/src/app/shared/forms/fields.ts) con tipo y con los mismos límites del contrato. El error aparece debajo de su campo, y al enviar, el foco pasa al primero. Los problemas que devuelve la API se colocan en el campo que nombran.

- El registro tiene tres pasos con un turno en vivo al lado. Cada paso se valida antes de abrir el siguiente.
- Las operaciones de contratos y pagos muestran un resumen antes de enviarse.
- Los selectores buscan en el servidor, así que los usuarios nunca escriben identificadores.

## Listas

[ResourceList](../../Frontend/src/app/shared/records/components/resource-list.ts) ofrece búsqueda, paginación y los estados de carga, vacío y error. Muestra una tabla en pantallas anchas y tarjetas en teléfonos. Cada área declara sus columnas y las acciones de cada rol. [ListFooter](../../Frontend/src/app/shared/ui/list-footer.ts) cierra cada lista, y el detalle del dashboard, con los controles de página y la hora en que se cargaron los datos, tomada de `meta.timestamp`. Permanece visible cuando los registros caben en una página, para que todas las secciones se vean igual. Todas las listas usan páginas desde cero, un tamaño inicial de 10 y un máximo de 100. El servidor impone un orden estable y trata los comodines como texto literal.

## Lenguaje visual

La interfaz se construye alrededor del turno numerado. El petróleo marca las acciones, el caléndula se reserva para el turno, y los valores y códigos usan cifras tabulares. Los tokens están en el [preset de PrimeNG](../../Frontend/src/app/core/theme/theme.ts), con valores claros y oscuros. PrimeFlex resuelve la distribución. [styles.scss](../../Frontend/src/styles.scss) contiene solo lo que ninguno de los dos ofrece. Las fuentes se sirven desde la aplicación para mantener estricta la política de seguridad de contenido.

## Importación de archivos

El navegador lee archivos .xlsx y CSV de hasta 500 filas y 1 MB, y envía las filas una por una a los endpoints que crean un solo registro. Por eso una importación puede completarse en parte, y solo hay que repetir las filas fallidas. Revisa los [formatos de archivo](../../Frontend/README.md).

## Consecuencias

Agregar una sección exige una entrada de menú en la base de datos, una etiqueta, una ruta y autorización en el backend. PrimeNG 22 necesita una clave de licencia para ocultar su aviso.
