import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { MessageModule } from 'primeng/message';
import { ApiFailure, describeFailure } from '@core/http/api-failure';
import { SessionService } from '@core/session/session.service';
import { SessionStore } from '@core/session/session.store';
import { MyTickets } from '@features/tickets/components/my-tickets';
import { TicketList } from '@features/tickets/components/ticket-list';
import { UserList } from '@features/users/components/user-list';
import { roleLabels } from '@shared/formatting/labels';
import { Metric, MetricStrip } from '@shared/ui/metric-strip';
import { PageHeader } from '@shared/ui/page-header';

const summaries = {
  ADMIN: 'Revisa las cuentas que esperan aprobación y el trabajo del día.',
  MANAGER: 'Asigna los turnos en espera a una caja con cajero disponible.',
  CASHIER: 'Abre tu caja y atiende los turnos que tienes asignados.',
  CUSTOMER: 'Consulta tus turnos y pide uno nuevo cuando lo necesites.',
};

@Component({
  selector: 'app-home-page',
  imports: [MessageModule, MetricStrip, MyTickets, PageHeader, TicketList, UserList],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `@if (profile(); as person) {
    <app-page-header [heading]="'Hola, ' + person.username" [summary]="summaries[person.role]" />
    <p class="mt-0 mb-4 flex flex-wrap column-gap-4 row-gap-2">
      <span><i class="pi pi-id-card mr-2" aria-hidden="true"></i>{{ roles[person.role] }}</span>
      <span><i class="pi pi-envelope mr-2" aria-hidden="true"></i>{{ person.email }}</span>
    </p>
    @if (error()) {
      <p-message severity="error" class="mb-3 block">{{ error() }}</p-message>
    }
    <app-metric-strip class="block mb-5" [metrics]="metrics()" />
    @switch (person.role) {
      @case ('CUSTOMER') {
        <app-my-tickets (changed)="refresh()" />
      }
      @case ('ADMIN') {
        <h2 class="display text-2xl mt-0 mb-3">Cuentas de usuario</h2>
        <app-user-list (changed)="refresh()" />
      }
      @default {
        <h2 class="display text-2xl mt-0 mb-3">Turnos</h2>
        <app-ticket-list (changed)="refresh()" />
      }
    }
  }`,
})
export class HomePage {
  private readonly sessions = inject(SessionService);
  protected readonly profile = inject(SessionStore).profile;
  protected readonly summaries = summaries;
  protected readonly roles = roleLabels;
  protected readonly error = signal('');
  protected readonly metrics = computed<Metric[]>(() => {
    const profile = this.profile();
    if (!profile) return [];
    if (profile.role === 'CUSTOMER')
      return [
        { label: 'En espera', value: profile.waiting },
        { label: 'En atención', value: profile.inProgress },
        { label: 'Atendidos', value: profile.completed },
      ];
    const attended = { label: 'Turnos atendidos hoy', value: profile.attended };
    return profile.role === 'CASHIER'
      ? [attended]
      : [attended, { label: 'Usuarios por aprobar', value: profile.pending }];
  });

  constructor() {
    this.refresh();
  }

  refresh() {
    this.sessions.refreshProfile().subscribe({
      next: () => this.error.set(''),
      error: (failure: ApiFailure) => this.error.set(describeFailure(failure)),
    });
  }
}
