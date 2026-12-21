import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { BillingService } from '../../api/api/billing.service';
import { CustomersService } from '../../api/api/customers.service';
import { IdentityService } from '../../api/api/identity.service';
import { QueueService } from '../../api/api/queue.service';
import { CustomerInput } from '../../api/model/customerInput';
import { EditUser } from '../../api/model/editUser';
import { NewUser } from '../../api/model/newUser';
import { NewTicket } from '../../api/model/newTicket';
import { Cashier } from '../../api/model/cashier';
import { ServiceInput } from '../../api/model/serviceInput';
import { customerFields, serviceFields, userFields, Row } from './fields';

export interface Action {
  title: string;
  fields: string[];
  /** Asks the user to check a summary before the request is sent. */
  review?: boolean;
  danger?: boolean;
  run: (value: Row) => Observable<unknown>;
}
export interface ResultPage {
  data: object[];
  meta: { pagination: { totalElements: number } | null };
}

@Injectable({ providedIn: 'root' })
export class Operations {
  private readonly customers = inject(CustomersService);
  private readonly users = inject(IdentityService);
  private readonly queue = inject(QueueService);
  private readonly billing = inject(BillingService);

  list(
    section: string,
    page: number,
    size: number,
    search?: string,
    status?: string,
  ): Observable<ResultPage> {
    const args: [number, number, string?] = [page, size, search || undefined];
    switch (section) {
      case 'customers':
        return this.customers.customers(...args);
      case 'users':
        return this.users.users(...args);
      case 'tickets':
        return this.queue.tickets(
          ...args,
          (status || undefined) as Parameters<QueueService['tickets']>[3],
        );
      case 'cashiers':
        return this.users.cashiers(...args);
      case 'registers':
        return this.queue.registers(...args);
      case 'contracts':
        return this.billing.contracts(...args);
      case 'payments':
        return this.billing.payments(...args);
      case 'services':
        return this.billing.services(...args);
      case 'methods':
        return this.billing.methods(...args);
      default:
        throw new Error('Unknown resource');
    }
  }

  create(section: string, role: string): Action | undefined {
    switch (section) {
      case 'customers':
        return {
          title: 'Registrar cliente',
          fields: customerFields,
          run: (v) => this.customers.createCustomer(v as unknown as CustomerInput),
        };
      case 'users':
        return {
          title: 'Crear usuario',
          fields: userFields,
          run: (v) => this.users.createUser(v as unknown as NewUser),
        };
      case 'tickets':
        if (role === 'CUSTOMER')
          return {
            title: 'Solicitar turno',
            fields: ['type'],
            run: (v) => this.queue.requestTicket({ type: v['type'] as NewTicket.TypeEnum }),
          };
        if (role === 'CASHIER')
          return {
            title: 'Emitir turno',
            fields: ['customerId', 'type'],
            run: (v) =>
              this.queue.createTicket({
                customerId: Number(v['customerId']),
                type: v['type'] as NewTicket.TypeEnum,
              }),
          };
        break;
      case 'registers':
        if (role !== 'ADMIN') break;
        return {
          title: 'Crear caja',
          fields: ['name'],
          run: (v) => this.queue.createRegister({ name: String(v['name']) }),
        };
      case 'services':
        if (role !== 'ADMIN') break;
        return {
          title: 'Crear plan',
          fields: serviceFields,
          run: (v) => this.billing.createService(v as unknown as ServiceInput),
        };
      case 'methods':
        if (role !== 'ADMIN') break;
        return {
          title: 'Crear forma de pago',
          fields: ['name'],
          run: (v) => this.billing.createMethod({ name: String(v['name']) }),
        };
    }
    return undefined;
  }

  actions(section: string, role: string, user: number, row: Row): Action[] {
    const id = Number(row['id']);
    switch (section) {
      case 'customers':
        return [
          {
            title: 'Editar',
            fields: customerFields,
            run: (v) => this.customers.editCustomer(id, v as unknown as CustomerInput),
          },
          {
            title: row['status'] === 'ACTIVE' ? 'Suspender' : 'Reactivar',
            fields: [],
            run: () =>
              this.customers.changeCustomerStatus(id, {
                status: row['status'] === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE',
              }),
          },
          {
            title: 'Dar de baja',
            fields: [],
            danger: true,
            run: () => this.customers.deleteCustomer(id),
          },
        ];
      case 'users':
        if (role !== 'ADMIN') return [];
        return row['status'] === 'PENDING'
          ? [{ title: 'Aprobar', fields: [], run: () => this.users.approve(id) }]
          : [
              {
                title: 'Editar',
                fields: ['username', 'email', 'role', 'status'],
                run: (v) => this.users.editUser(id, v as unknown as EditUser),
              },
              {
                title: 'Dar de baja',
                fields: [],
                danger: true,
                run: () => this.users.deleteUser(id),
              },
            ];
      case 'registers':
        return this.registerActions(role, user, id, row);
      case 'services':
        if (role !== 'ADMIN') break;
        return [
          {
            title: 'Editar',
            fields: serviceFields,
            run: (v) => this.billing.editService(id, v as unknown as ServiceInput),
          },
          {
            title: 'Dar de baja',
            fields: [],
            danger: true,
            run: () => this.billing.deleteService(id),
          },
        ];
      case 'methods':
        if (role !== 'ADMIN') break;
        return [
          {
            title: 'Editar',
            fields: ['name'],
            run: (v) => this.billing.editMethod(id, { name: String(v['name']) }),
          },
          {
            title: 'Dar de baja',
            fields: [],
            danger: true,
            run: () => this.billing.deleteMethod(id),
          },
        ];
      case 'contracts':
        if (role !== 'ADMIN' || !['CANCELLED', 'REPLACED'].includes(String(row['status']))) break;
        return [
          { title: 'Archivar', fields: [], danger: true, run: () => this.billing.archive(id) },
        ];
      case 'payments':
        if (role !== 'ADMIN') break;
        return [
          { title: 'Anular', fields: [], danger: true, run: () => this.billing.voidPayment(id) },
        ];
      case 'tickets':
        return this.ticketActions(role, row);
    }
    return [];
  }

  private registerActions(role: string, user: number, id: number, row: Row): Action[] {
    const cashiers = row['cashiers'] as Cashier[];
    if (role === 'ADMIN')
      return [
        {
          title: 'Editar',
          fields: ['name'],
          run: (v) => this.queue.editRegister(id, { name: String(v['name']) }),
        },
        {
          title: 'Dar de baja',
          fields: [],
          danger: true,
          run: () => this.queue.deleteRegister(id),
        },
      ];
    if (role === 'MANAGER') {
      const available: Action[] = [];
      if (cashiers.length < 2)
        available.push({
          title: 'Asignar cajero',
          fields: ['cashierId'],
          run: (v) => this.queue.assign(id, { cashierId: Number(v['cashierId']) }),
        });
      for (const cashier of cashiers)
        available.push({
          title: `Retirar a ${cashier.username}`,
          fields: [],
          danger: true,
          run: () => this.queue.unassign(id, cashier.id),
        });
      return available;
    }
    if (!cashiers.some((cashier) => cashier.id === user)) return [];
    switch (row['session']) {
      case 'AVAILABLE':
        return [{ title: 'Abrir caja', fields: [], run: () => this.queue.openRegister(id) }];
      case 'PREVIOUS':
        return [{ title: 'Retomar caja', fields: [], run: () => this.queue.openRegister(id) }];
      case 'CURRENT':
        return [{ title: 'Cerrar caja', fields: [], run: () => this.queue.closeRegister(id) }];
      default:
        return [];
    }
  }

  private ticketActions(role: string, row: Row): Action[] {
    const ticketId = Number(row['id']);
    if (row['status'] === 'WAITING' && role === 'MANAGER')
      return [
        {
          title: 'Asignar',
          fields: ['registerId', 'cashierId'],
          run: (v) =>
            this.queue.routeTicket(ticketId, {
              registerId: Number(v['registerId']),
              cashierId: Number(v['cashierId']),
            }),
        },
        {
          title: 'Cancelar',
          fields: [],
          danger: true,
          run: () => this.queue.deleteTicket(ticketId),
        },
      ];
    if (role !== 'CASHIER') return [];
    if (row['status'] === 'WAITING')
      return [{ title: 'Atender', fields: [], run: () => this.queue.startTicket(ticketId) }];
    if (row['status'] !== 'IN_PROGRESS') return [];
    switch (row['type']) {
      case 'SUBSCRIPTION':
        return [
          {
            title: 'Contratar',
            fields: ['serviceId', 'methodId', 'endDate'],
            review: true,
            run: (v) =>
              this.billing.subscribe({
                ticketId,
                customerId: Number(row['customerId']),
                serviceId: Number(v['serviceId']),
                methodId: Number(v['methodId']),
                endDate: String(v['endDate']),
              }),
          },
        ];
      case 'CHANGE_PLAN':
        return [
          {
            title: 'Cambiar plan',
            fields: ['contractId', 'serviceId'],
            review: true,
            run: (v) =>
              this.billing.changePlan(Number(v['contractId']), {
                ticketId,
                serviceId: Number(v['serviceId']),
              }),
          },
        ];
      case 'CHANGE_METHOD':
        return [
          {
            title: 'Cambiar forma de pago',
            fields: ['contractId', 'methodId'],
            review: true,
            run: (v) =>
              this.billing.changeMethod(Number(v['contractId']), {
                ticketId,
                methodId: Number(v['methodId']),
              }),
          },
        ];
      case 'CANCELLATION':
        return [
          {
            title: 'Cancelar contrato',
            danger: true,
            fields: ['contractId'],
            review: true,
            run: (v) => this.billing.cancel(Number(v['contractId']), { ticketId }),
          },
        ];
      case 'PAYMENT':
        return [
          {
            title: 'Registrar pago',
            fields: ['contractId', 'amount'],
            review: true,
            run: (v) =>
              this.billing.pay({
                ticketId,
                contractId: Number(v['contractId']),
                amount: Number(v['amount']),
              }),
          },
        ];
      default:
        return [];
    }
  }
}
