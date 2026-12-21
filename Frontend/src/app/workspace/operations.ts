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
import { customerFields, userFields, Row } from './fields';

export interface Action {
  title: string;
  fields: string[];
  run: (value: Row) => Observable<unknown>;
}
export interface ResultPage {
  data: object[];
  meta: { pagination: { totalElements: number; hasNext: boolean; hasPrevious: boolean } };
}

@Injectable({ providedIn: 'root' })
export class Operations {
  private readonly customers = inject(CustomersService);
  private readonly users = inject(IdentityService);
  private readonly queue = inject(QueueService);
  private readonly billing = inject(BillingService);

  list(section: string, page: number, search?: string, status?: string): Observable<ResultPage> {
    const args: [number, number, string?] = [page, 10, search || undefined];
    switch (section) {
      case 'customers':
        return this.customers.customers(...args);
      case 'users':
        return this.users.users(...args);
      case 'tickets':
        return this.queue.tickets(page,10,search || undefined,status || undefined);
      case 'cashiers':return this.users.cashiers(...args);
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
                customerId: +v['customerId'],
                type: v['type'] as NewTicket.TypeEnum,
              }),
          };
    }
    return undefined;
  }

  actions(section: string, role: string, row: Row): Action[] {
    const id = +row['id'];
    switch (section) {
      case 'customers':
        return [
          {
            title: 'Editar',
            fields: customerFields,
            run: (v) => this.customers.editCustomer(id, v as unknown as CustomerInput),
          },
          {
            title:row['status']==='ACTIVE'?'Suspender':'Reactivar',fields:[],
            run:()=>this.customers.changeCustomerStatus(id,{status:row['status']==='ACTIVE'?'INACTIVE':'ACTIVE'}),
          },
          { title: 'Dar de baja', fields: [], run: () => this.customers.deleteCustomer(id) },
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
              { title: 'Dar de baja', fields: [], run: () => this.users.deleteUser(id) },
            ];
      case 'registers':
        if (role === 'MANAGER')
          return [
            {
              title: 'Asignar cajero',
              fields: ['cashierId'],
              run: (v) => this.queue.assign(id, { cashierId: +v['cashierId'] }),
            },
            {
              title: 'Retirar cajero',
              fields: ['cashierId'],
              run: (v) => this.queue.unassign(id, +v['cashierId']),
            },
          ];
        if (role === 'CASHIER')
          return row['occupied']
            ? [{ title: 'Cerrar caja', fields: [], run: () => this.queue.closeRegister(id) }]
            : [{ title: 'Abrir caja', fields: [], run: () => this.queue.openRegister(id) }];
        break;
      case 'tickets':
        return this.ticketActions(role, row);
    }
    return [];
  }

  private ticketActions(role: string, row: Row): Action[] {
    const ticketId = +row['id'];
    if (row['status'] === 'WAITING' && role === 'MANAGER')
      return [
        {
          title: 'Asignar',
          fields: ['registerId', 'cashierId'],
          run: (v) =>
            this.queue.routeTicket(ticketId, { registerId: +v['registerId'], cashierId: +v['cashierId'] }),
        },
        { title: 'Cancelar', fields: [], run: () => this.queue.deleteTicket(ticketId) },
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
            run: (v) =>
              this.billing.subscribe({
                ticketId,
                customerId: +row['customerId'],
                serviceId: +v['serviceId'],
                methodId: +v['methodId'],
                endDate: String(v['endDate']),
              }),
          },
        ];
      case 'CHANGE_PLAN':
        return [
          {
            title: 'Cambiar plan',
            fields: ['contractId', 'serviceId'],
            run: (v) => this.billing.changePlan(+v['contractId'], { ticketId, serviceId: +v['serviceId'] }),
          },
        ];
      case 'CHANGE_METHOD':
        return [
          {
            title: 'Cambiar forma de pago',
            fields: ['contractId', 'methodId'],
            run: (v) => this.billing.changeMethod(+v['contractId'], { ticketId, methodId: +v['methodId'] }),
          },
        ];
      case 'CANCELLATION':
        return [
          {
            title: 'Cancelar contrato',
            fields: ['contractId'],
            run: (v) => this.billing.cancel(+v['contractId'], { ticketId }),
          },
        ];
      case 'PAYMENT':
        return [
          {
            title: 'Registrar pago',
            fields: ['contractId', 'amount'],
            run: (v) => this.billing.pay({ ticketId, contractId: +v['contractId'], amount: +v['amount'] }),
          },
        ];
      default:
        return [];
    }
  }
}
