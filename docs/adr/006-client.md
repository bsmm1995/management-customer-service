# ADR 006 · Angular navigation, search and file imports

**Status** Accepted

## Decision

Keep English names in code, documentation, URLs, database objects and API messages. Visible text uses Ecuadorian Spanish. Do not display raw error responses. Keep JavaDoc for non-obvious contracts and document HTTP behavior in OpenAPI.

Use a lazy [workspace](../../Frontend/src/app/workspace/routes.ts) with PrimeNG, reactive forms and typed generated services. The login flow obtains a profile and menu from the API. Guards validate the menu route. The backend remains responsible for permissions. The token lives in memory. Refreshing the browser signs out the local UI. A reset link carries a single-use token in its fragment.

[Operations](../../Frontend/src/app/workspace/operations.ts) maps a section and role to allowed controls. [Desk](../../Frontend/src/app/workspace/desk.ts) handles forms, loading, pagination, CSV and search cancellation. Contract operations appear on the active ticket. The customer directory sends exact identification in a POST body. Selectors search customers, cashiers, registers, plans and contracts on the server, so users never type identifiers. Contract and payment operations show a summary before they are sent. Adding a section requires a database menu entry, a Spanish label, a service mapping and backend authorization.

All resource lists use server pagination, zero-based page numbers, default size 10 and maximum 100. Clients do not choose SQL columns or direction. The server imposes stable order. Search treats wildcard characters literally. The ticket status and dashboard date range are business filters. Dashboard account counts are current snapshots. The date range applies to completed activity and distinct participating registers, managers and cashiers.

## Alternatives and consequences

Choose CSV, one of the two formats allowed by the exercise. Reuse validated single-record endpoints to avoid maintaining two sets of business rules. The browser validates up to 500 rows and 1 MB before sending requests sequentially. This is not an atomic batch. Preserve leading zeros and retry only failed rows. [File formats](../../Frontend/README.md).

The shared desk avoids duplicating tables but includes some type assertions at form boundaries. PrimeNG 22 needs a license key to hide its notice. After changing the workspace, verify labels, empty states, navigation between sections, mobile layout, contrast in both color schemes and counts after a mutation.
