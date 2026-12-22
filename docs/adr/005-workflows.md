# ADR 005 · Counter service and contract history

**Status** Accepted

## Decision

Everything a cashier does for a customer starts from a ticket. Being assigned to a register, having opened it and serving a ticket are three different things, and each one is checked separately.

| Actor | Operations and limits |
| --- | --- |
| Administrator | Creates active staff, approves pending accounts, edits or blocks staff, maintains registers, plans and payment methods, views the dashboard, voids payments and archives terminated contracts. |
| Manager | Proposes staff, sees own pending requests, searches active cashiers, assigns register slots and routes waiting tickets. |
| Cashier | Maintains customers, opens an assigned register, starts an assigned ticket and completes the corresponding billing operation. |
| Customer | Self-registers with a subscription ticket, sees personal tickets and requests further services. |

Self-registration and the counter issue tickets through [TicketIssuanceUseCase](../../Backend/src/main/java/com/managementcustomerservice/queue/application/port/in/TicketIssuanceUseCase.java). An account created at the counter can have no linked login. An identification stays unique even after the customer is retired. Suspending is reversible and retiring hides the record. Neither is allowed with unfinished tickets, and retiring also requires having no current contract.

## State transitions

- A register has two places for cashiers and one session at a time. Opening it locks its row and checks the assignment, the previous session and any unfinished ticket. The same cashier may take over a register left open by their own earlier session, because reloading the browser discards the token.
- A ticket moves from WAITING to IN_PROGRESS to COMPLETED. A manager may retire a waiting ticket. Each prefix has its own counter, with up to 9,999 codes per day. Prefixes are defined in [TicketType](../../Backend/src/main/java/com/managementcustomerservice/queue/domain/model/TicketType.java).
- [ContractService](../../Backend/src/main/java/com/managementcustomerservice/billing/application/service/ContractService.java) and [PaymentService](../../Backend/src/main/java/com/managementcustomerservice/billing/application/service/PaymentService.java) check the actor. [TicketCompletionUseCase](../../Backend/src/main/java/com/managementcustomerservice/queue/application/port/in/TicketCompletionUseCase.java) matches ticket, customer, cashier, session and operation. Completing the ticket and recording the result share a transaction. A later failure must roll both changes back.
- Subscription creates ACTIVE. A change of plan marks the previous row REPLACED and inserts RENEWED linked by previous_id, retaining the end date and payment method. A payment method change updates the current row. Cancellation sets CANCELLED and the Ecuador business date. Each payment has one unique ticket and an amount in USD that covers whole months of the price stored in the contract.

## Limits of the model

Service plans and payment methods start with seeded values. An item used by a current contract cannot be retired. Payments carry no card data and issue no invoice. A customer can have several contracts. No job closes expired contracts. They stop being current because every rule compares the end date with today.

## Verification

The [requirements page](../requirements.md) describes how to try each step. The integration tests check that a second cashier cannot open a register that is in use.
