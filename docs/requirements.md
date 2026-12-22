# Technical exercise acceptance checklist

Page numbers refer to the five-page Java Spring Boot and Angular exercise. The table maps requirements to implementation evidence and acceptance checks. A source reference alone does not establish that a workflow passed in a running environment.

| Pages | Requirement | Evidence | Acceptance check |
| --- | --- | --- | --- |
| 2–3 | Roles and staff approval | [Staff management](../Backend/src/main/java/com/managementcustomerservice/identity/application/service/StaffManagementService.java) | Create a cashier as a manager. Reject login until an administrator approves the account. Verify a manager cannot approve it. Reject duplicate usernames and invalid credentials. |
| 2–3 | Customer registration and lookup | [Customers](../Backend/src/main/java/com/managementcustomerservice/customer/application/service) | Register once, confirm a subscription ticket and reject a duplicate identification number without creating another login. As a cashier, look up the original customer by identification, edit the record and test status changes separately from retirement. |
| 2–3 | Input validation | [OpenAPI schemas](openapi.yaml) | Check username lengths 8–20 with letters and digits, password lengths 8–30 with uppercase and digit, numeric identification lengths 10–13, phone starting with 09 and at least 10 digits, and both address fields at least 20 characters. Test each boundary and one invalid value. |
| 2–3 | Register capacity and exclusive use | [Register service](../Backend/src/main/java/com/managementcustomerservice/queue/application/service/CashRegisterService.java) | Assign two cashiers and reject a third. Race two sessions to open the same register. Only one may serve tickets. Finish work before closing and handing over. |
| 2–3 | Ticket lifecycle | [Queue](../Backend/src/main/java/com/managementcustomerservice/queue) | Issue, list, route, start and complete a ticket. Cancel a separate waiting ticket. Check two uppercase letters and four digits, concurrent numbering, customer ownership and the active-contract requirement for non-subscription operations. |
| 2–3 | Contracts and payments | [Billing](../Backend/src/main/java/com/managementcustomerservice/billing) | Subscribe, record payment, change payment method and switch plans using a fresh matching ticket for each operation. Verify the old contract is replaced and the end date is preserved. Cancel the replacement, verify its final date and archive an eligible contract. |
| 3 | Standard JSON, error codes and traceability | [HTTP adapters](../Backend/src/main/java/com/managementcustomerservice/shared/infrastructure/adapter/in/rest) | Compare request IDs across headers, logs and response metadata. Check validation errors, forbidden actions, missing records and conflicts against the catalog below. |
| 3 | Layering, persistence and logical deletion | [Architecture decisions](adr/README.md), [changesets](../Backend/src/main/resources/db/changelog) | Inspect the JPA mappings and SQL adapters. Verify retired records remain in storage, disappear from operational queries and retain audit data. |
| 4–5 | Login, recovery, role menu and protected routes | [Angular application](../Frontend/src/app), [security decision](adr/004-authentication.md) | Test all four roles. Compare navigation with database menu entries. Try a forbidden deep link and direct API request. Reset a password through the test mailbox and reject both a reused link and the previous session. |
| 4 | Welcome and dashboard | [Home page](../Frontend/src/app/features/home), [dashboard](../Frontend/src/app/features/dashboard) | Compare daily totals for cashier, assigning manager and administrator. Check pending approvals for managers and personal tickets by state for customers. Verify only administrators see the dashboard and that its detail by register, cashier and manager matches the totals. Date filters apply to completed work. Account indicators reflect current sessions and blocks. |
| 2–3 | Catalogs and registers | [Catalog services](../Backend/src/main/java/com/managementcustomerservice/billing/application/service), [register service](../Backend/src/main/java/com/managementcustomerservice/queue/application/service/CashRegisterService.java) | As administrator, create, edit and retire a plan, a payment method and a register. Reject a duplicate name. Reject retirement of an item used by a current contract or of an open register. |
| 4–5 | Maintenance, bulk imports and feedback | [Record lists and imports](../Frontend/src/app/shared/records) | Import staff as administrator and customers as cashier. Exercise malformed and duplicate rows, loading, success and failure feedback. Check route protection and pagination. Repeat with an .xlsx and a .csv file. |
| 3, 5 | Swagger, containers, SQL and Postman | [Compose](../compose.yaml), [SQL function](../Backend/src/main/resources/db/changelog/002-functions-and-triggers.sql), [collection](../postman/customer-service.postman_collection.json) | Follow the [setup guide](../README.md) on a clean test database. Open /docs.html through the frontend proxy, load the specification and exercise login, registration and business operations. |
| 1, 5 | Submission | Git history and repository URL | Confirm the first and final commits, remote visibility and submission deadline. Repository delivery and email notification are separate from application verification. |

## Response catalog

| HTTP | Meaning or application codes |
| --- | --- |
| 200 / 201 / 204 | Success with data / created identifier / no response body |
| 400 | `VALIDATION_FAILED`, `INVALID_RANGE`, `INVALID_RESET_TOKEN` |
| 401 / 403 | `INVALID_CREDENTIALS` or `UNAUTHORIZED` / `ACCESS_DENIED` |
| 404 | `RESOURCE_NOT_FOUND` |
| 405 / 406 / 415 | `METHOD_NOT_ALLOWED` / `NOT_ACCEPTABLE` / `UNSUPPORTED_MEDIA_TYPE` |
| 409 | `ACTIVE_CONTRACT`, `CASHIER_ALREADY_ASSIGNED`, `CASHIER_NOT_ASSIGNED`, `CASHIER_UNAVAILABLE`, `CASH_REGISTER_ALREADY_IN_USE`, `CASH_REGISTER_CAPACITY_EXCEEDED`, `CASH_REGISTER_NOT_OPEN`, `CATALOG_IN_USE`, `CONFLICT`, `CONTRACT_NOT_CURRENT`, `CONTRACT_REQUIRED`, `DAILY_TICKETS_EXHAUSTED`, `INVALID_ACCOUNT_STATE`, `OPEN_TICKETS`, `SAME_PAYMENT_METHOD`, `SAME_SERVICE`, `SERVICE_IN_PROGRESS`, `TICKET_MISMATCH`, `TICKET_NOT_WAITING` |
| 413 / 429 | `PAYLOAD_TOO_LARGE` / `TOO_MANY_REQUESTS` |
| 422 / 500 / 503 | `AMOUNT_MISMATCH`, `INVALID_END_DATE` / `INTERNAL_SERVER_ERROR` / `SERVICE_UNAVAILABLE` |

Every body has `meta`. Successful responses add `data` and failed ones add `error`.

## Test data and execution

Use an isolated test database. Run Postman requests individually by role. Configure local credentials as described in the collection. IDs returned by create requests populate collection variables. Inspect them before changing or retiring a record. A plan change saves the former contract as `previousContractId`. When archiving that contract, explicitly select its ID. Set `ticketStatus` to the desired state or remove the filter. Add optional `from` and `to` query parameters to the dashboard as ISO dates.

Excel (.xlsx) and CSV files must keep these column names and order. Preserve leading zeros in phone and identification values. Use synthetic data and disposable credentials.

- Staff: `username,email,role,password`
- Customers: `firstName,lastName,identification,email,phone,address,addressReference`

The [PostgreSQL tests](../Backend/src/test/java/com/managementcustomerservice/integration/PostgresIntegrationTest.java) exercise numbering and audit history. The [workflow tests](../Backend/src/test/java/com/managementcustomerservice/integration/CustomerServiceFlowIntegrationTest.java) run the complete journey by role over HTTP and compare every response with the contract. The [README](../README.md) lists the known limits.
