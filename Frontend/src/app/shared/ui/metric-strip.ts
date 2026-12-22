import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { SkeletonModule } from 'primeng/skeleton';
import { formatNumber } from '@shared/formatting/format';

export interface Metric {
  label: string;
  value: number | undefined;
}

/** Related figures in one surface, so they read as a group instead of loose cards. */
@Component({
  selector: 'app-metric-strip',
  imports: [SkeletonModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<dl class="metric-strip surface-card border-1 surface-border border-round-xl m-0">
    @for (metric of metrics(); track metric.label) {
      <div class="flex flex-column-reverse justify-content-end gap-1 p-3 md:p-4">
        <dt class="text-color-secondary">{{ metric.label }}</dt>
        <dd class="display text-4xl m-0 tabular">
          @if (metric.value === undefined) {
            <p-skeleton width="4rem" height="2.5rem" />
          } @else {
            {{ format(metric.value) }}
          }
        </dd>
      </div>
    }
  </dl>`,
})
export class MetricStrip {
  readonly metrics = input.required<Metric[]>();
  protected readonly format = formatNumber;
}
