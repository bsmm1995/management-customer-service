import { ChangeDetectionStrategy, Component, input } from '@angular/core';

@Component({
  selector: 'app-metric-card',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { class: 'col-6 md:col-4 xl:col-3' },
  template: `<div class="surface-card border-1 surface-border border-round p-3 h-full">
    <div class="text-color-secondary text-sm">{{ label() }}</div>
    <div class="text-3xl font-semibold mt-2 tabular">{{ value() ?? '—' }}</div>
  </div>`,
})
export class MetricCard {
  readonly label = input.required<string>();
  readonly value = input.required<number | undefined>();
}
