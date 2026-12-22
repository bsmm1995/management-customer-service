import { ChangeDetectionStrategy, Component, inject, output } from '@angular/core';
import { TicketsService } from '@api/api/tickets.service';
import { Ticket } from '@api/model/ticket';
import { TicketStatus } from '@api/model/ticketStatus';
import { SessionStore } from '@core/session/session.store';
import { EMPTY } from '@shared/formatting/format';
import { optionsOf, ticketStatuses, ticketTypeLabels } from '@shared/formatting/labels';
import { Resource } from '@shared/records/models/resource';
import { ResourceList } from '@shared/records/components/resource-list';
import { TicketActions } from '@features/tickets/ticket-actions';

@Component({
  selector: 'app-ticket-list',
  imports: [ResourceList],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<app-resource-list [resource]="resource" (changed)="changed.emit()" />`,
})
export class TicketList {
  readonly changed = output<void>();
  private readonly api = inject(TicketsService);
  private readonly operations = inject(TicketActions);
  private readonly role = inject(SessionStore).profile()?.role;

  protected readonly resource: Resource<Ticket> = {
    searchLabel: 'Buscar por código',
    empty: { title: 'No hay turnos', hint: 'Los turnos nuevos aparecerán aquí.' },
    stages: optionsOf(ticketStatuses),
    columns: [
      { header: 'Turno', value: (ticket) => ticket.code },
      { header: 'Trámite', value: (ticket) => ticketTypeLabels[ticket.type] },
      { header: 'Cliente', value: (ticket) => ticket.customerName },
      { header: 'Caja', value: (ticket) => ticket.registerName ?? EMPTY },
      { header: 'Cajero', value: (ticket) => ticket.cashierName ?? EMPTY },
      {
        header: 'Estado',
        value: (ticket) => ticketStatuses[ticket.status].label,
        status: (ticket) => ticketStatuses[ticket.status],
      },
    ],
    load: ({ page, size, search, stage }) =>
      this.api.listTickets(page, size, search, stage as TicketStatus | undefined),
    create: this.operations.creationFor(this.role),
    actions: (ticket) => this.operations.actionsFor(this.role, ticket),
  };
}
