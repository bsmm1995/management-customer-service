import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { PasswordModule } from 'primeng/password';
import { finalize, forkJoin, switchMap, tap } from 'rxjs';
import { IdentityService } from '../api/api/identity.service';
import { messages } from './messages';
import { SessionStore } from './session';

@Component({
  selector: 'app-auth-page',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    ButtonModule,
    CardModule,
    InputTextModule,
    MessageModule,
    PasswordModule,
  ],
  templateUrl: './auth-page.html',
})
export class AuthPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly api = inject(IdentityService);
  private readonly session = inject(SessionStore);
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly changeDetector = inject(ChangeDetectorRef);
  readonly mode = this.route.snapshot.data['mode'] as 'login' | 'forgot' | 'reset';
  readonly token = this.mode === 'reset' ? window.location.hash.slice(1) : '';
  readonly login = this.fb.group({
    username: [
      '',
      [Validators.required, Validators.pattern(/^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]{8,20}$/)],
    ],
    password: ['', Validators.required],
  });
  readonly forgot = this.fb.group({
    email: [
      '',
      [Validators.required, Validators.email, Validators.minLength(5), Validators.maxLength(254)],
    ],
  });
  readonly reset = this.fb.group({
    password: ['', [Validators.required, Validators.pattern(/^(?=.*[A-Z])(?=.*[0-9]).{8,30}$/)]],
    confirm: ['', Validators.required],
  });
  loading = false;
  error = '';
  success = '';

  constructor() {
    if (this.mode === 'reset' && window.location.hash) {
      window.history.replaceState(
        window.history.state,
        '',
        window.location.pathname + window.location.search,
      );
    }
  }

  submit() {
    if (this.loading) return;
    this.error = '';
    this.success = '';
    if (this.mode === 'login') {
      if (this.login.invalid) {
        this.login.markAllAsTouched();
        return;
      }
      this.loading = true;
      this.api
        .login(this.login.getRawValue())
        .pipe(
          tap((result) => {
            this.session.token = result.data.token;
          }),
          switchMap(() => forkJoin({ profile: this.api.profile(), menu: this.api.menu(0, 100) })),
          finalize(() => {
            this.loading = false;
            this.changeDetector.markForCheck();
          }),
        )
        .subscribe({
          next: ({ profile, menu }) => {
            this.session.profile.set(profile.data);
            this.session.menu.set(menu.data.map((item) => item.path));
            void this.router.navigateByUrl('/welcome');
          },
          error: (err) => {
            this.session.clear();
            this.error = err.status === 401 ? messages.loginRejected : messages.loginFailed;
          },
        });
    } else if (this.mode === 'forgot') {
      if (this.forgot.invalid) {
        this.forgot.markAllAsTouched();
        return;
      }
      this.loading = true;
      this.api
        .forgot(this.forgot.getRawValue())
        .pipe(
          finalize(() => {
            this.loading = false;
            this.changeDetector.markForCheck();
          }),
        )
        .subscribe({
          next: () => {
            this.success = messages.recoveryRequested;
          },
          error: () => {
            this.error = messages.requestFailed;
          },
        });
    } else {
      if (!/^[0-9a-f]{64}$/.test(this.token)) {
        this.error = messages.resetLinkMalformed;
        return;
      }
      if (this.reset.invalid || this.reset.value.password !== this.reset.value.confirm) {
        this.reset.markAllAsTouched();
        this.error = messages.passwordMismatch;
        return;
      }
      this.loading = true;
      this.api
        .reset({ token: this.token, password: this.reset.getRawValue().password })
        .pipe(
          finalize(() => {
            this.loading = false;
            this.changeDetector.markForCheck();
          }),
        )
        .subscribe({
          next: () => {
            this.success = messages.passwordUpdated;
            this.reset.reset();
          },
          error: (err) => {
            this.error = err.status === 400 ? messages.resetLinkExpired : messages.resetFailed;
          },
        });
    }
  }
}
