import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { paths } from '@core/navigation/navigation';

@Component({
  selector: 'app-access-card',
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<section
    class="surface-card border-1 surface-border border-round-xl p-4 md:p-5 max-w-30rem mx-auto"
  >
    <h1 class="display text-3xl m-0">{{ heading() }}</h1>
    <p class="mt-2 mb-4 text-color-secondary line-height-3">{{ summary() }}</p>
    <ng-content />
    <a [routerLink]="login" class="inline-flex align-items-center gap-2 mt-4 py-2">
      <i class="pi pi-arrow-left" aria-hidden="true"></i>Volver al inicio de sesión
    </a>
  </section>`,
})
export class AccessCard {
  readonly heading = input.required<string>();
  readonly summary = input.required<string>();
  protected readonly login = paths.login;
}
