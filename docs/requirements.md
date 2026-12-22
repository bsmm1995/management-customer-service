# Requirements and how to check them

Page numbers refer to the exercise. The `Start here` folder of the [Postman collection](postman/customer-service.postman_collection.json) creates an account for each role.

| Page | Requirement | Code | How to check it |
| --- | --- | --- | --- |
| 2–3 | Roles and staff approval | [Staff management](../Backend/src/main/java/com/managementcustomerservice/identity/application/service/StaffManagementService.java) | As manager, create a cashier. The new account cannot sign in until the administrator approves it, and the manager cannot approve it. |
| 2–3 | Customer registration and lookup | [Customers](../Backend/src/main/java/com/managementcustomerservice/customer/application/service) | Register from the login page and note the subscription ticket. Try the same identification again: it is rejected and no second login appears. As cashier, find the customer by identification and edit the record. |
| 2–3 | Input validation | [OpenAPI schemas](openapi.yaml) | Username of 8–20 letters and digits, password of 8–30 with an uppercase letter and a digit, identification of 10–13 digits, phone starting with 09 and at least 10 digits, address and reference of 20–100 characters. |
| 2–3 | Two cashiers per register, one at a time | [Register service](../Backend/src/main/java/com/managementcustomerservice/queue/application/service/CashRegisterService.java) | Assign two cashiers and try a third. Then open the same register with both cashiers in two browsers: only the first one succeeds. |
| 2–3 | Tickets | [Queue](../Backend/src/main/java/com/managementcustomerservice/queue) | Request, assign, start and complete a ticket. Codes have two letters and four digits. Without a current contract, a customer can only request a subscription. |
| 2–3 | Contracts and payments | [Billing](../Backend/src/main/java/com/managementcustomerservice/billing) | Subscribe, pay, change the payment method, change the plan and cancel. Each operation needs its own ticket. After a plan change the old contract is marked as replaced and the new one keeps the end date. |
| 2–3 | Plans, payment methods and registers | [Catalog services](../Backend/src/main/java/com/managementcustomerservice/billing/application/service) | As administrator, create, edit and retire one of each. A plan used by a current contract cannot be retired. |
| 3 | JSON responses, error codes and traceability | [HTTP adapters](../Backend/src/main/java/com/managementcustomerservice/shared/infrastructure/adapter/in/rest) | Cause an error and look for its `meta.requestId` in the backend log. The [contract](openapi.yaml) lists every code. |
| 3 | JPA, stored function and logical deletion | [Database scripts](../Backend/src/main/resources/db/changelog) | Retire a customer. It leaves the lists, but the row stays in the table with `deleted_at` and the user who retired it. |
| 4–5 | Login, recovery, role menu and protected routes | [Angular application](../Frontend/src/app), [ADR 004](adr/004-authentication.md) | Compare the menu of the four roles, then type the address of a section that belongs to another role. Reload any section: it stays open. Reset a password with the message that arrives in Mailpit. |
| 4 | Welcome and dashboard | [Home](../Frontend/src/app/features/home), [dashboard](../Frontend/src/app/features/dashboard) | Compare the totals of the cashier, the manager and the administrator. Only the administrator sees the dashboard. |
| 4–5 | Bulk import | [Record lists and imports](../Frontend/src/app/shared/records) | Import staff as administrator and customers as cashier, with an .xlsx and a .csv file. Include a wrong row to see how it is reported. The [formats](../Frontend/README.md) list the columns. |
| 3, 5 | Swagger, Docker and Postman | [Compose](../compose.yaml), [collection](postman/customer-service.postman_collection.json) | Follow the [README](../README.md) and open `/docs.html`. |

## Using the Postman collection

Run the `Start here` folder first, and again when the tokens expire after 30 minutes. Then send the requests one by one. Each one uses the token of a role that can run it, and creating a record saves its identifier for the next requests. Every contract operation needs its own ticket: send `createTicket`, `routeTicket` and `startTicket`, and then `subscribe`, `pay`, `changePlan`, `changeMethod` or `cancel`, in that order. After a plan change, the old contract is in `previousContractId`. Copy it to `contractId` to archive it.

## Automated tests

The [workflow tests](../Backend/src/test/java/com/managementcustomerservice/integration/CustomerServiceFlowIntegrationTest.java) run the whole journey by role over HTTP and compare every response with the contract. The [PostgreSQL tests](../Backend/src/test/java/com/managementcustomerservice/integration/PostgresIntegrationTest.java) cover concurrent ticket numbering and audit data. The README explains how to run them.
