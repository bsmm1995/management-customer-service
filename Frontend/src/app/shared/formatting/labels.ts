import { AccountStatus } from '@api/model/accountStatus';
import { ContractStatus } from '@api/model/contractStatus';
import { CustomerStatus } from '@api/model/customerStatus';
import { RegisterOccupancy } from '@api/model/registerOccupancy';
import { Role } from '@api/model/role';
import { TicketStatus } from '@api/model/ticketStatus';
import { TicketType } from '@api/model/ticketType';

export interface Status {
  label: string;
  severity: 'success' | 'info' | 'warn' | 'danger' | 'secondary';
  icon: string;
}

export interface Option<T = string | number> {
  value: T;
  label: string;
}

const active: Status = { label: 'Activo', severity: 'success', icon: 'pi pi-check' };

export const roleLabels: Record<Role, string> = {
  ADMIN: 'Administrador',
  MANAGER: 'Gestor',
  CASHIER: 'Cajero',
  CUSTOMER: 'Cliente',
};

export const ticketTypeLabels: Record<TicketType, string> = {
  SUBSCRIPTION: 'Contratación',
  PAYMENT: 'Pago',
  CHANGE_PLAN: 'Cambio de plan',
  CHANGE_METHOD: 'Cambio de forma de pago',
  CANCELLATION: 'Cancelación de contrato',
};

export const ticketStatuses: Record<TicketStatus, Status> = {
  WAITING: { label: 'En espera', severity: 'warn', icon: 'pi pi-clock' },
  IN_PROGRESS: { label: 'En atención', severity: 'info', icon: 'pi pi-headphones' },
  COMPLETED: { label: 'Atendido', severity: 'success', icon: 'pi pi-check' },
};

export const accountStatuses: Record<AccountStatus, Status> = {
  ACTIVE: active,
  PENDING: { label: 'Por aprobar', severity: 'warn', icon: 'pi pi-clock' },
  BLOCKED: { label: 'Bloqueado', severity: 'danger', icon: 'pi pi-lock' },
};

export const customerStatuses: Record<CustomerStatus, Status> = {
  ACTIVE: active,
  INACTIVE: { label: 'Suspendido', severity: 'secondary', icon: 'pi pi-pause' },
};

export const contractStatuses: Record<ContractStatus, Status> = {
  ACTIVE: { label: 'Vigente', severity: 'success', icon: 'pi pi-check' },
  RENEWED: { label: 'Renovado', severity: 'success', icon: 'pi pi-refresh' },
  REPLACED: { label: 'Sustituido', severity: 'secondary', icon: 'pi pi-history' },
  CANCELLED: { label: 'Cancelado', severity: 'danger', icon: 'pi pi-times' },
};

export const registerOccupancies: Record<RegisterOccupancy, Status> = {
  AVAILABLE: { label: 'Disponible', severity: 'secondary', icon: 'pi pi-circle' },
  CURRENT: { label: 'Abierta por ti', severity: 'success', icon: 'pi pi-check' },
  PREVIOUS: { label: 'Sesión anterior', severity: 'warn', icon: 'pi pi-history' },
  OCCUPIED: { label: 'Ocupada', severity: 'info', icon: 'pi pi-user' },
};

export const optionsOf = <T extends string>(labels: Record<T, string | Status>): Option<T>[] =>
  (Object.entries(labels) as [T, string | Status][]).map(([value, label]) => ({
    value,
    label: typeof label === 'string' ? label : label.label,
  }));
