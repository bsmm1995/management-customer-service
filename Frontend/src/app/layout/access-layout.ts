import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Brand } from '@shared/ui/brand';

/** Pages for people without a session. */
@Component({
  selector: 'app-access-layout',
  imports: [RouterOutlet, Brand],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<div class="min-h-screen flex flex-column">
    <header class="px-3 md:px-6 py-4"><app-brand /></header>
    <main class="flex-1 flex align-items-start px-3 md:px-6 pb-6 lg:pt-6">
      <div class="w-full max-w-screen-lg mx-auto"><router-outlet /></div>
    </main>
  </div>`,
})
export class AccessLayout {}
