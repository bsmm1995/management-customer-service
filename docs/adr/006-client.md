# ADR 006 · Angular structure, forms and visual language

**Status** Accepted

## Structure

| Folder | Holds |
| --- | --- |
| [`core`](../../Frontend/src/app/core) | Session, guards, interceptor, failure messages, theme and navigation |
| [`layout`](../../Frontend/src/app/layout) | Public and signed-in page frames |
| [`shared`](../../Frontend/src/app/shared) | Forms, record lists, labels, formats and small visual components |
| [`features`](../../Frontend/src/app/features) | One folder for each business area, loaded on demand |

Every feature keeps its routed screens in `pages` and the parts they use in `components`.

Services and models come from the generated client. Components are standalone, use signals and `OnPush`, and keep requests out of templates. Guards and menus guide navigation. The API decides permissions.

Keep English names in code, documentation, addresses and API messages. Visible text uses Ecuadorian Spanish. Failure messages come from the stable `code` of a problem. The token lives in memory, so a browser reload signs out.

## Forms

Each form declares typed [fields](../../Frontend/src/app/shared/forms/fields.ts) with the same limits as the contract. An error appears under its field, and submitting moves the focus to the first one. Problems returned by the API are placed on the field they name.

- Registration has three steps with a live ticket beside it. Each step validates before the next one opens.
- Contract and payment operations show a summary before they are sent.
- Selectors search on the server, so users never type identifiers.

## Lists

[ResourceList](../../Frontend/src/app/shared/records/components/resource-list.ts) provides search, pagination, loading, empty and failed states. It shows a table on wide screens and cards on phones. A feature declares its columns and the actions of each role. [ListFooter](../../Frontend/src/app/shared/ui/list-footer.ts) closes every list, and the dashboard detail, with the page controls and the time the data was loaded, taken from `meta.timestamp`. It stays visible when the records fit on one page, so all sections look the same. All lists use zero-based pages, a default size of 10 and a maximum of 100. The server imposes a stable order and treats wildcard characters literally.

## Visual language

The interface is built around the numbered ticket. Petrol marks actions, marigold is reserved for the ticket, and amounts and codes use tabular figures. Tokens live in the [PrimeNG preset](../../Frontend/src/app/core/theme/theme.ts), with light and dark values. PrimeFlex provides layout. [styles.scss](../../Frontend/src/styles.scss) holds only what neither provides. Fonts are served from the application so that the content security policy can stay strict.

## File imports

The browser reads .xlsx and CSV files of up to 500 rows and 1 MB and sends the rows one by one to the endpoints that create a single record. An import can therefore succeed in part, and only the failed rows need another try. See the [file formats](../../Frontend/README.md).

## Consequences

Adding a section requires a database menu entry, a label, a route and backend authorization. PrimeNG 22 needs a license key to hide its notice.
