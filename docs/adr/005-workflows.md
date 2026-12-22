# ADR 005 · Counter service and contract history

**Status** Accepted

## Decision

Use a customer ticket as the unit of service. A cashier assignment is not a login session. A login session is not permission to settle a ticket at another register. Keep these three checks separate.

| Actor | Operations and limits |
| --- | --- |
| Administrator | Creates active staff, approves pending accounts, edits or blocks staff, maintains registers, plans and payment methods, views the dashboard, voids payments and archives terminated contracts. |
| Manager | Proposes staff, sees own pending requests, searches active cashiers, assigns register slots and routes waiting tickets. |
| Cashier | Maintains customers, opens an assigned register, starts an assigned ticket and completes the corresponding billing operation. |
| Customer | Self-registers with a subscription ticket, sees personal tickets and requests further services. |

Self-registration and the counter issue tickets through [TicketIssuanceUseCase](../../Backend/src/main/java/com/managementcustomerservice/queue/application/port/in/TicketIssuanceUseCase.java). An account created at the counter can have no linked login. Identification stays unique even after retirement. Suspension is reversible. Retirement hides the record. Both must reject unfinished tickets. Retirement also checks for a current agreement.

## State transitions

- A manager has two physical assignment slots per register. A register row holds one session. Opening locks that row and checks assignment, session expiry and unfinished work. The same cashier may take over a register left open by their own earlier session, because reloading the browser discards the token.
- A ticket moves from WAITING to IN_PROGRESS to COMPLETED. A manager may retire a waiting ticket. The date and prefix identify a counter, which supports 9,999 codes per local day. Prefixes are defined in [TicketType](../../Backend/src/main/java/com/managementcustomerservice/queue/domain/model/TicketType.java).
- [ContractService](../../Backend/src/main/java/com/managementcustomerservice/billing/application/service/ContractService.java) and [PaymentService](../../Backend/src/main/java/com/managementcustomerservice/billing/application/service/PaymentService.java) check the actor. [TicketCompletionUseCase](../../Backend/src/main/java/com/managementcustomerservice/queue/application/port/in/TicketCompletionUseCase.java) matches ticket, customer, cashier, session and operation. Completing the ticket and recording the result share a transaction. A later failure must roll both changes back.
- Subscription creates ACTIVE. A change of plan marks the previous row REPLACED and inserts RENEWED linked by previous_id, retaining the end date and payment method. A payment method change updates the current row. Cancellation sets CANCELLED and the Ecuador business date. Each payment has one unique ticket and an amount in USD that covers whole months of the price stored in the contract.

## Assumptions to confirm

The example schema allowed changes. Service plans and payment methods start with seeded values. An item used by a current contract cannot be retired. The current exercise records payments without card data, invoicing or external settlement. It allows multiple agreements per customer. There is no automated expiry job. Check whether a single live contract, exceptional reassignment after session expiry or separate removal of assignments must be added before extending the model.

## Verification

Run the [acceptance checklist](../requirements.md) with independent sessions. Race the third slot, competing register opens and two attempts to settle one ticket. Verify rollback after an invalid plan. Repeat after logout, token expiry and suspension. Confirm manager totals count only tickets routed by that manager.
