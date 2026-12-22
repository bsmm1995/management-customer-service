import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { TagModule } from 'primeng/tag';
import { Status } from '@shared/formatting/labels';

/** State with text, icon and colour, so colour is never the only signal. */
@Component({
  selector: 'app-status-tag',
  imports: [TagModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<p-tag
    [value]="status().label"
    [severity]="status().severity"
    [icon]="status().icon"
    class="white-space-nowrap"
  />`,
})
export class StatusTag {
  readonly status = input.required<Status>();
}
