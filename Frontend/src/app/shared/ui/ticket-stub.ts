import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { Status } from '@shared/formatting/labels';
import { StatusTag } from './status-tag';

/** A queue ticket as the paper one from the counter: number, errand and where to go. */
@Component({
  selector: 'app-ticket-stub',
  imports: [StatusTag],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<article class="ticket h-full flex flex-column">
    <div class="p-4 pb-3 flex align-items-start justify-content-between gap-3">
      <div>
        <p class="m-0 text-sm">Turno</p>
        <p class="display text-5xl m-0 tabular">{{ code() }}</p>
      </div>
      @if (status(); as current) {
        <app-status-tag [status]="current" />
      }
    </div>
    <div class="ticket-cut"></div>
    <div class="p-4 pt-3 flex-1">
      <p class="m-0 font-semibold">{{ errand() }}</p>
      <p class="m-0 mt-1 text-sm">{{ place() }}</p>
    </div>
  </article>`,
})
export class TicketStub {
  readonly code = input.required<string>();
  readonly errand = input.required<string>();
  readonly place = input.required<string>();
  readonly status = input<Status>();
}
