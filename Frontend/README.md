# Customer service console

Run npm commands from the repository root. [Setup and verification](../README.md) includes the API and SMTP configuration.

The token lives in memory. After a reload, an `HttpOnly` cookie restores the session until it expires, 30 minutes after signing in. Tabs of the same browser share that cookie, so use a private window to sign in with a second account.
PrimeNG 22 requires a PrimeUI license key. Set `PRIMEUI_LICENSE` when building the image. Without it the application works and PrimeNG displays a notice.
The menu comes from the API according to the role.

## Excel and CSV imports

Use an .xlsx workbook or a UTF-8 .csv file with a header, at most 500 data rows and a maximum size of 1 MB. Only the first sheet of a workbook is read.
In Excel, format the identification and phone columns as text. Otherwise Excel removes the leading zeros and the row is rejected.
In CSV, quote values containing commas. Identifiers and phone numbers are text, including any leading zeros.

- Staff (administrator): `username,email,role,password`. Roles are `CASHIER` and `MANAGER`.
- Customers (cashier): `firstName,lastName,identification,email,phone,address,addressReference`.

The browser checks the file before submitting rows in order to the same endpoints used for single records. Each row is saved on its own, so after a partial failure only the failed rows need another try.

The [samples](../docs/samples) folder has valid files to try. Each one holds different records, so all of them can be imported into the same installation. A file can only be imported once, because usernames, emails and identifications are unique.

| File | Sign in as | Section | Rows |
| --- | --- | --- | --- |
| [customers.xlsx](../docs/samples/customers.xlsx), [customers.csv](../docs/samples/customers.csv) | Cashier | Clientes | 12 each |
| [staff.xlsx](../docs/samples/staff.xlsx), [staff.csv](../docs/samples/staff.csv) | Administrator | Usuarios | 6 each |

The people are fictitious and the passwords are public, so use these files only in local installations.
