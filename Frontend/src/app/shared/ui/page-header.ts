import { ChangeDetectionStrategy, Component, input } from '@angular/core';

@Component({
  selector: 'app-page-header',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<header class="mb-4">
    <h1 class="display text-3xl md:text-4xl m-0">{{ heading() }}</h1>
    <p class="mt-2 mb-0 text-color-secondary line-height-3 max-w-screen-md">{{ summary() }}</p>
  </header>`,
})
export class PageHeader {
  readonly heading = input.required<string>();
  readonly summary = input.required<string>();
}
