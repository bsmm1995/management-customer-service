import { ChangeDetectionStrategy, Component, inject, OnInit, output, signal } from '@angular/core';
import { TicketsService } from '@api/api/tickets.service';
import { Ticket } from '@api/model/ticket';
import { ButtonModule } from 'primeng/button';
import { MessageModule } from 'primeng/message';
import { SkeletonModule } from 'primeng/skeleton';
import { ApiFailure, describeFailure } from '@core/http/api-failure';
import { ticketStatuses, ticketTypeLabels } from '@shared/formatting/labels';
import { RecordForm } from '@shared/records/components/record-form';
import { TicketStub } from '@shared/ui/ticket-stub';
import { TicketActions } from '@features/tickets/ticket-actions';

const RECENT = 50;

/** Open tickets of the signed-in customer, drawn like the paper ones from the counter. */
@Component({
  selector: 'app-my-tickets',
  imports: [ButtonModule, MessageModule, SkeletonModule, RecordForm, TicketStub],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './my-tickets.html',
})
export class MyTickets implements OnInit {
  readonly changed = output<void>();
  private readonly api = inject(TicketsService);
  protected readonly request = inject(TicketActions).request;
  protected readonly types = ticketTypeLabels;
  protected readonly statuses = ticketStatuses;
  protected readonly tickets = signal<Ticket[] | null>(null);
  protected readonly requesting = signal(false);
  protected readonly error = signal('');

  ngOnInit() {
    this.load();
  }

  protected load() {
    this.error.set('');
    this.api.listTickets(0, RECENT).subscribe({
      next: ({ data }) => this.tickets.set(data.filter(({ status }) => status !== 'COMPLETED')),
      error: (failure: ApiFailure) => this.error.set(describeFailure(failure)),
    });
  }

  protected place({ registerName, cashierName }: Ticket) {
    return registerName
      ? `Caja ${registerName}, con ${cashierName}`
      : 'Te asignaremos una caja en unos minutos.';
  }

  requested() {
    this.requesting.set(false);
    this.load();
    this.changed.emit();
  }
}
