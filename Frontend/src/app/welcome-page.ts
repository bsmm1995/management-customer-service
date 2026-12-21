import { Dashboard } from './workspace/dashboard';
import { Desk } from './workspace/desk';
import { labels } from './workspace/fields';
import { MetricCard } from './workspace/metric-card';
import { ButtonModule } from 'primeng/button';
import { MessageModule } from 'primeng/message';
import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { ActivatedRoute, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { finalize } from 'rxjs';
import { IdentityService } from '../api/api/identity.service';
import { messages } from './messages';
import { SessionStore } from './session';

@Component({
  selector: 'app-welcome-page',
  imports: [RouterLink, RouterLinkActive, ButtonModule, MessageModule, Dashboard, Desk, MetricCard],
  templateUrl: './welcome-page.html',
})
export class WelcomePage {
  readonly session = inject(SessionStore);
  readonly route = inject(ActivatedRoute).parent!;
  private readonly router = inject(Router);
  private readonly api = inject(IdentityService);
  private readonly changeDetector = inject(ChangeDetectorRef);
  loading = false;
  error = '';

  readonly labels = labels;

  logout() {
    if (this.loading) return;
    this.loading = true;
    this.error = '';
    this.api
      .logout()
      .pipe(
        finalize(() => {
          this.loading = false;
          this.changeDetector.markForCheck();
        }),
      )
      .subscribe({
        next: () => this.finishLogout(),
        error: (err) => {
          if (err.status === 401) this.finishLogout();
          else this.error = messages.logoutFailed;
        },
      });
  }

  private finishLogout() {
    this.session.clear();
    void this.router.navigateByUrl('/login');
  }
}
