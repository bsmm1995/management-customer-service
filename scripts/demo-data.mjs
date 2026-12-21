/**
 * Creates one account per role and a small working day through the public API.
 * Passwords are random. They are written to .env.demo, which Git ignores.
 */
import { randomBytes } from "node:crypto";
import { existsSync, readFileSync, writeFileSync } from "node:fs";
import { parseEnv } from "node:util";

const API = `${process.env.API_URL ?? "http://localhost:8080"}/api/v1`;
const ENV_FILE = ".env";
const DEMO_FILE = ".env.demo";
const DAY_MS = 86_400_000;
const CONTRACT_DAYS = 365;

if (existsSync(DEMO_FILE)) {
  console.log(
    `${DEMO_FILE} already exists. Remove it to create new accounts on an empty database.`,
  );
  process.exit(0);
}

const env = parseEnv(readFileSync(ENV_FILE, "utf8"));
const password = () => `Aa1${randomBytes(9).toString("hex")}`;

async function call(token, method, path, body) {
  const response = await fetch(`${API}${path}`, {
    method,
    headers: {
      ...(token && { Authorization: `Bearer ${token}` }),
      ...(body && { "Content-Type": "application/json" }),
    },
    body: body && JSON.stringify(body),
  });
  const text = await response.text();
  if (!response.ok)
    throw new Error(`${method} ${path} returned ${response.status}: ${text}`);
  return text ? JSON.parse(text).data : undefined;
}

const listOf = (token, path) => call(token, "GET", path);

const signIn = async ({ username, password }) =>
  (await call("", "POST", "/auth/login", { username, password })).token;

const customer = (
  firstName,
  lastName,
  identification,
  phone,
  address,
  addressReference,
) => ({
  firstName,
  lastName,
  identification,
  phone,
  address,
  addressReference,
  email: `${firstName}.${lastName}@example.com`.toLowerCase(),
});

const admin = {
  username: env.ADMIN_USERNAME ?? "operator1",
  password: env.ADMIN_PASSWORD,
};
const manager = { username: "gestor2026", password: password() };
const cashier = { username: "cajero2026", password: password() };
const client = { username: "cliente2026", password: password() };

const adminToken = await signIn(admin);
for (const [account, role] of [
  [manager, "MANAGER"],
  [cashier, "CASHIER"],
  [{ username: "cajero2027", password: password() }, "CASHIER"],
])
  await call(adminToken, "POST", "/users", {
    ...account,
    role,
    email: `${account.username}@example.com`,
  });
const users = await listOf(adminToken, "/users");
const cashierId = users.find((user) => user.username === cashier.username).id;
const waiting = users
  .filter((user) => user.status === "PENDING")
  .map((user) => user.id);
if (waiting.includes(cashierId))
  await call(adminToken, "PATCH", `/users/${cashierId}/approval`);

await call("", "POST", "/registration", {
  ...customer(
    "Lucia",
    "Andrade",
    "0918273645",
    "0991234567",
    "Avenida de las Américas 245, Guayaquil",
    "Edificio azul frente al parque",
  ),
  ...client,
});

writeFileSync(
  DEMO_FILE,
  [
    `# The administrator is ${admin.username}. Its password is ADMIN_PASSWORD in ${ENV_FILE}.`,
    `MANAGER_USERNAME=${manager.username}`,
    `MANAGER_PASSWORD=${manager.password}`,
    `CASHIER_USERNAME=${cashier.username}`,
    `CASHIER_PASSWORD=${cashier.password}`,
    `CUSTOMER_USERNAME=${client.username}`,
    `CUSTOMER_PASSWORD=${client.password}`,
    "",
  ].join("\n"),
);

const managerToken = await signIn(manager);
const cashierToken = await signIn(cashier);
const registers = await listOf(managerToken, "/registers");
const register = registers[0];
await call(managerToken, "PUT", `/registers/${register.id}/assignments`, {
  cashierId,
});
await call(cashierToken, "POST", `/registers/${register.id}/session`);

const people = [
  customer(
    "Marco",
    "Villacis",
    "1715926403",
    "0987654321",
    "Calle Amazonas 1520 y Colón, Quito",
    "Casa blanca junto a la farmacia",
  ),
  customer(
    "Elena",
    "Cordero",
    "0104837291",
    "0976543210",
    "Avenida Solano 310 y Remigio, Cuenca",
    "Diagonal al colegio Benigno Malo",
  ),
];
for (const person of people)
  await call(cashierToken, "POST", "/customers", person);
const customers = await listOf(cashierToken, "/customers");
const [marco, elena] = people.map(
  ({ identification }) =>
    customers.find((found) => found.identification === identification).id,
);
const plans = await listOf(cashierToken, "/services");
const methods = await listOf(cashierToken, "/payment-methods");

async function serve(customerId, type) {
  await call(cashierToken, "POST", "/tickets", { customerId, type });
  const tickets = await listOf(managerToken, "/tickets");
  const ticket = tickets.find(
    (found) => found.customerId === customerId && found.status === "WAITING",
  );
  await call(managerToken, "PUT", `/tickets/${ticket.id}/assignment`, {
    registerId: register.id,
    cashierId,
  });
  await call(cashierToken, "PATCH", `/tickets/${ticket.id}/start`);
  return ticket.id;
}

const endDate = new Date(Date.now() + CONTRACT_DAYS * DAY_MS)
  .toISOString()
  .slice(0, 10);
await call(cashierToken, "POST", "/contracts", {
  ticketId: await serve(marco, "SUBSCRIPTION"),
  customerId: marco,
  serviceId: plans[0].id,
  methodId: methods[0].id,
  endDate,
});
const contracts = await listOf(cashierToken, `/contracts?customerId=${marco}`);
await call(cashierToken, "POST", "/payments", {
  ticketId: await serve(marco, "PAYMENT"),
  contractId: contracts[0].id,
  amount: plans[0].price,
});
await call(cashierToken, "POST", "/tickets", {
  customerId: elena,
  type: "SUBSCRIPTION",
});

console.log(`Demo accounts are ready. Read ${DEMO_FILE}.`);
