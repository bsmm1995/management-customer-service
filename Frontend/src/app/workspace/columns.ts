import { labels, Row } from './fields';

export const columns: Record<string, string[]> = {
  users: ['username', 'email', 'role', 'status', 'approvedBy', 'approvedAt'],
  cashiers: ['username'],
  customers: ['firstName', 'lastName', 'identification', 'email', 'phone', 'status'],
  registers: ['name', 'cashiers', 'session'],
  tickets: ['code', 'type', 'customerName', 'registerName', 'cashierName', 'status'],
  services: ['name', 'description', 'equipment', 'speedMbps', 'price'],
  methods: ['name'],
  contracts: ['id', 'customerName', 'serviceName', 'methodName', 'startDate', 'endDate', 'status'],
  payments: ['id', 'contractId', 'paidAt', 'amount'],
};

const EMPTY = '—';
const usd = new Intl.NumberFormat('es-EC', { style: 'currency', currency: 'USD' });
const calendarDate = new Intl.DateTimeFormat('es-EC', { dateStyle: 'medium', timeZone: 'UTC' });
const moment = new Intl.DateTimeFormat('es-EC', {
  dateStyle: 'medium',
  timeStyle: 'short',
  timeZone: 'America/Guayaquil',
});

export const isTag = (key: string) => key === 'status' || key === 'session';
export const isNumeric = (key: string) =>
  ['speedMbps', 'price', 'amount', 'attended'].includes(key);

export function display(key: string, row: Row): string {
  const value = row[key];
  if (value === null || value === undefined || value === '') return EMPTY;
  switch (key) {
    case 'cashiers':
      return (
        (value as { username: string }[]).map((cashier) => cashier.username).join(', ') || EMPTY
      );
    case 'price':
    case 'amount':
      return usd.format(Number(value));
    case 'startDate':
    case 'endDate':
      return calendarDate.format(new Date(String(value)));
    case 'approvedAt':
    case 'paidAt':
      return moment.format(new Date(String(value)));
    case 'status':
    case 'session':
    case 'type':
    case 'role':
      return labels[String(value)] ?? String(value);
    default:
      return String(value);
  }
}

export type Severity = 'success' | 'info' | 'warn' | 'danger' | 'secondary';

const severities: Record<string, Severity> = {
  ACTIVE: 'success',
  RENEWED: 'success',
  COMPLETED: 'success',
  AVAILABLE: 'success',
  CURRENT: 'info',
  IN_PROGRESS: 'info',
  PENDING: 'warn',
  WAITING: 'warn',
  PREVIOUS: 'warn',
  BLOCKED: 'danger',
};

export const severity = (value: unknown): Severity => severities[String(value)] ?? 'secondary';
