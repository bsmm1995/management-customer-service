import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { NgTemplateOutlet } from '@angular/common';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { DrawerModule } from 'primeng/drawer';
import { MessageModule } from 'primeng/message';
import { finalize } from 'rxjs';
import { ApiFailure, describeFailure } from '@core/http/api-failure';
import { APP_NAME, homeSection, paths, sections } from '@core/navigation/navigation';
import { SessionService } from '@core/session/session.service';
import { SessionStore } from '@core/session/session.store';
import { roleLabels } from '@shared/formatting/labels';
import { Brand } from '@shared/ui/brand';

@Component({
  selector: 'app-workspace-layout',
  imports: [
    NgTemplateOutlet,
    RouterLink,
    RouterLinkActive,
    RouterOutlet,
    ButtonModule,
    DrawerModule,
    MessageModule,
    Brand,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './workspace-layout.html',
})
export class WorkspaceLayout {
  private readonly router = inject(Router);
  private readonly sessions = inject(SessionService);
  protected readonly profile = inject(SessionStore).profile;
  private readonly menu = inject(SessionStore).menu;
  protected readonly roles = roleLabels;
  protected readonly home = paths.home;
  protected readonly homeLabel = `${APP_NAME}, inicio`;
  protected readonly open = signal(false);
  protected readonly leaving = signal(false);
  protected readonly error = signal('');
  protected readonly links = computed(() => [
    { ...homeSection, path: paths.home },
    ...this.menu()
      .filter((path) => sections[path])
      .map((path) => ({ ...sections[path], path: `/${path}` })),
  ]);

  signOut() {
    if (this.leaving()) return;
    this.leaving.set(true);
    this.error.set('');
    this.sessions
      .signOut()
      .pipe(finalize(() => this.leaving.set(false)))
      .subscribe({
        next: () => void this.router.navigateByUrl(paths.login),
        error: (failure: ApiFailure) => {
          this.open.set(false);
          this.error.set(describeFailure(failure));
        },
      });
  }
}
