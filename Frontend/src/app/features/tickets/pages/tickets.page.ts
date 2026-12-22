import { ChangeDetectionStrategy, Component } from '@angular/core';
import { PageHeader } from '@shared/ui/page-header';
import { TicketList } from '@features/tickets/components/ticket-list';

@Component({
  selector: 'app-tickets-page',
  imports: [PageHeader, TicketList],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<app-page-header
      heading="Turnos"
      summary="Cada turno guarda su trámite, la caja que lo atiende y su estado."
    />
    <app-ticket-list />`,
})
export class TicketsPage {}
