import { inject, Injectable } from '@angular/core';
import { ContractsService } from '@api/api/contracts.service';
import { PaymentsService } from '@api/api/payments.service';
import { TicketsService } from '@api/api/tickets.service';
import { CancelContractRequest } from '@api/model/cancelContractRequest';
import { ChangePaymentMethodRequest } from '@api/model/changePaymentMethodRequest';
import { ChangePlanRequest } from '@api/model/changePlanRequest';
import { CreateContractRequest } from '@api/model/createContractRequest';
import { CreatePaymentRequest } from '@api/model/createPaymentRequest';
import { CreateTicketRequest } from '@api/model/createTicketRequest';
import { Role } from '@api/model/role';
import { Ticket } from '@api/model/ticket';
import { TicketAssignmentRequest } from '@api/model/ticketAssignmentRequest';
import { TicketSelfServiceRequest } from '@api/model/ticketSelfServiceRequest';
import { TicketType } from '@api/model/ticketType';
import { Field } from '@shared/forms/field';
import { amountField } from '@shared/forms/fields';
import { Lookups } from '@shared/forms/lookups';
import { optionsOf, ticketTypeLabels } from '@shared/formatting/labels';
import { RecordAction, recordAction } from '@shared/records/models/record-action';

/** Values of the form, which leaves out the ticket and the customer already known. */
type OnContract<T> = Omit<T, 'ticketId'> & { contractId: number };

const type: Field = {
  key: 'type',
  label: 'Trámite',
  kind: 'choice',
  options: optionsOf(ticketTypeLabels),
};

const endDate: Field = {
  key: 'endDate',
  label: 'Fin del contrato',
  kind: 'date',
  hint: 'Una fecha posterior a hoy.',
};

/** Operations that each role can run on a ticket, including the errand that completes it. */
@Injectable({ providedIn: 'root' })
export class TicketActions {
  private readonly contracts = inject(ContractsService);
  private readonly lookups = inject(Lookups);
  private readonly payments = inject(PaymentsService);
  private readonly tickets = inject(TicketsService);
  private readonly errands: Record<TicketType, (ticket: Ticket) => RecordAction> = {
    SUBSCRIPTION: (ticket) => this.subscribe(ticket),
    PAYMENT: (ticket) => this.pay(ticket),
    CHANGE_PLAN: (ticket) => this.changePlan(ticket),
    CHANGE_METHOD: (ticket) => this.changeMethod(ticket),
    CANCELLATION: (ticket) => this.cancelContract(ticket),
  };

  readonly request = recordAction<TicketSelfServiceRequest>({
    label: 'Pedir turno',
    icon: 'pi pi-plus',
    description: 'Elige el trámite que harás en la oficina.',
    groups: [{ fields: [type] }],
    run: (ticket) => this.tickets.requestTicket(ticket),
  });

  private readonly issue = recordAction<CreateTicketRequest>({
    label: 'Emitir turno',
    icon: 'pi pi-plus',
    groups: [{ fields: [this.lookups.customer, type] }],
    run: (ticket) => this.tickets.createTicket(ticket),
  });

  creationFor(role: Role | undefined): RecordAction | undefined {
    if (role === 'CUSTOMER') return this.request;
    return role === 'CASHIER' ? this.issue : undefined;
  }

  actionsFor(role: Role | undefined, ticket: Ticket): RecordAction[] {
    const waiting = ticket.status === 'WAITING';
    if (role === 'MANAGER') return waiting ? [this.assign(ticket), this.cancel(ticket)] : [];
    if (role !== 'CASHIER') return [];
    if (waiting) return [this.start(ticket)];
    return ticket.status === 'IN_PROGRESS' ? [this.errands[ticket.type](ticket)] : [];
  }

  private assign({ id }: Ticket): RecordAction {
    return recordAction<TicketAssignmentRequest>({
      label: 'Asignar',
      icon: 'pi pi-directions',
      groups: [{ fields: [this.lookups.staffedRegister, this.lookups.registerCashier] }],
      run: (assignment) => this.tickets.assignTicket(id, assignment),
    });
  }

  private cancel({ id }: Ticket): RecordAction {
    return {
      label: 'Cancelar turno',
      icon: 'pi pi-times',
      danger: true,
      description: 'El cliente tendrá que pedir otro turno.',
      run: () => this.tickets.cancelTicket(id),
    };
  }

  private start({ id }: Ticket): RecordAction {
    return {
      label: 'Atender',
      icon: 'pi pi-play',
      description: 'El turno pasará a tu caja y quedará en atención.',
      run: () => this.tickets.startTicket(id),
    };
  }

  private subscribe({ id: ticketId, customerId }: Ticket): RecordAction {
    return recordAction<Omit<CreateContractRequest, 'ticketId' | 'customerId'>>({
      label: 'Contratar',
      icon: 'pi pi-file-plus',
      review: true,
      groups: [{ fields: [this.lookups.plan, this.lookups.paymentMethod, endDate] }],
      run: (terms) => this.contracts.createContract({ ...terms, ticketId, customerId }),
    });
  }

  private pay({ id: ticketId, customerId }: Ticket): RecordAction {
    return recordAction<Omit<CreatePaymentRequest, 'ticketId'>>({
      label: 'Registrar pago',
      icon: 'pi pi-wallet',
      review: true,
      groups: [{ fields: [this.lookups.contractOf(customerId), amountField] }],
      run: (payment) => this.payments.createPayment({ ...payment, ticketId }),
    });
  }

  private changePlan({ id: ticketId, customerId }: Ticket): RecordAction {
    return recordAction<OnContract<ChangePlanRequest>>({
      label: 'Cambiar plan',
      icon: 'pi pi-sync',
      review: true,
      groups: [{ fields: [this.lookups.contractOf(customerId), this.lookups.plan] }],
      run: ({ contractId, serviceId }) =>
        this.contracts.changeContractPlan(contractId, { ticketId, serviceId }),
    });
  }

  private changeMethod({ id: ticketId, customerId }: Ticket): RecordAction {
    return recordAction<OnContract<ChangePaymentMethodRequest>>({
      label: 'Cambiar forma de pago',
      icon: 'pi pi-credit-card',
      review: true,
      groups: [{ fields: [this.lookups.contractOf(customerId), this.lookups.paymentMethod] }],
      run: ({ contractId, methodId }) =>
        this.contracts.changeContractPaymentMethod(contractId, { ticketId, methodId }),
    });
  }

  private cancelContract({ id: ticketId, customerId }: Ticket): RecordAction {
    return recordAction<OnContract<CancelContractRequest>>({
      label: 'Cancelar contrato',
      icon: 'pi pi-times',
      review: true,
      danger: true,
      groups: [{ fields: [this.lookups.contractOf(customerId)] }],
      run: ({ contractId }) => this.contracts.cancelContract(contractId, { ticketId }),
    });
  }
}
