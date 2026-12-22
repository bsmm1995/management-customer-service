import { ChangeDetectionStrategy, Component } from '@angular/core';
import { APP_NAME } from '@core/navigation/navigation';

@Component({
  selector: 'app-brand',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { class: 'inline-flex align-items-center gap-2' },
  template: `<svg width="32" height="32" viewBox="0 0 32 32" aria-hidden="true">
      <path
        class="brand-ticket"
        d="M4 7a2 2 0 0 1 2-2h20a2 2 0 0 1 2 2v5a4 4 0 0 0 0 8v5a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-5a4 4 0 0 0 0-8Z"
      />
      <path
        class="brand-signal"
        d="M10 15.5a8.5 8.5 0 0 1 12 0M12.8 18.6a4.5 4.5 0 0 1 6.4 0M16 21.8v.2"
        fill="none"
        stroke-width="2.4"
        stroke-linecap="round"
      />
    </svg>
    <span class="display text-lg">{{ name }}</span>`,
})
export class Brand {
  protected readonly name = APP_NAME;
}
