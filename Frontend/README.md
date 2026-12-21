# Customer service console

Run npm commands from the repository root. [Setup and verification](../README.md) includes the API and SMTP configuration.

The application keeps bearer credentials in memory. Reloading the browser requires a fresh login.
PrimeNG 22 requires a PrimeUI license key. Set `PRIMEUI_LICENSE` when building the image. Without it the application works and PrimeNG displays a notice.
The server supplies menu routes by role. An HTTP 401 clears the active session.

## CSV imports

Use UTF-8 with a header, at most 500 data rows and a maximum file size of 1 MB.
Quote values containing commas. Identifiers and phone numbers are text, including any leading zeros.

- Staff (administrator): `username,email,role,password`. Roles are `CASHIER` and `MANAGER`.
- Customers (cashier): `firstName,lastName,identification,email,phone,address,addressReference`.

The browser checks the file before submitting rows in order to the same endpoints used for single records. Each successful row commits independently. Retry only failed rows. Do not commit files containing personal information or passwords.
