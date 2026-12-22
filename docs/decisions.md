# Decisions about the exercise

The exercise leaves some points open. This page records how each one was read, what was added and why, so every part of the delivery has a reason. The [architecture decisions](adr/README.md) cover the technical design.

## How each open point was read

| Exercise | Decision | Reason |
| --- | --- | --- |
| Page 3: the address and its reference have 20 to 100 characters | Both limits are kept as written | A shorter reference, such as the name of a park, would be more comfortable. A minimum of 5 was considered and rejected because the exercise states the limit explicitly. |
| Page 3: the username has 8 to 20 letters and digits, without special characters | An email address is not accepted as a username | The email is a separate field and serves to recover the password. The form explains the difference. |
| Page 4: bulk load from an Excel file (.xlsx or .csv) | Both formats are accepted | The text allows choosing one, but whoever tests it may try either. The older `.xls` format is not mentioned and is rejected. |
| Page 3: identification of 10 to 13 digits | Only the length and the digits are checked | The exercise does not ask to verify the check digit, so passports or test numbers keep working. |
| Page 3: a ticket has two letters and four digits | Numbering restarts every day and stops at 9999 with `DAILY_TICKETS_EXHAUSTED` | A fifth digit would break the requested format. |
| Page 2: the cashier registers payments, without further rules | A payment covers one or more whole months of the price agreed in the contract | Without this rule any amount would settle a ticket. |

## Statuses, types and roles without their own tables

The example schema has the tables `userstatus`, `statuscontract`, `attentionstatus`, `attentiontype` and `rol`. The exercise allows changing it, and one question decided each case: can an administrator add a value without changing the code?

| Values | Storage | Reason |
| --- | --- | --- |
| Payment methods | Table `methods` | The administrator creates them from the console, and no rule depends on a particular one. |
| Roles, account, ticket and contract statuses, ticket types | Java enum and a column with a `CHECK` | Each value has rules in the code. A new row would do nothing until somebody programs its behavior. |

A single catalog table for all of them was rejected. A simple foreign key to it would accept a ticket status in a contract, and it would tie the identity, queue and billing modules to the same table.

The cost is that a new status needs a migration and a deployment. If permissions become configurable, roles should move to their own table.

## What was added without being requested

| Addition | Reason |
| --- | --- |
| Agreed price stored in each contract | Editing a plan would otherwise change what existing customers signed. |
| Email of the customer copied to the login | A corrected address would otherwise never receive the recovery link. |
| Mailpit container | Password recovery needs a mailbox, and this one works without an external account. |
| Request limits and a temporary lock after five failures | They stop password guessing on a public login. |

## What was considered and left out

Privacy consent, a separate database role, a change history table, a forced password change for new staff and an identification check were evaluated and left out. They are reasonable in production, but the exercise does not ask for them and they made the solution harder to explain.
