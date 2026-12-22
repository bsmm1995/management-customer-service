import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { AuthenticationService } from '@api/api/authentication.service';
import { ButtonModule } from 'primeng/button';
import { MessageModule } from 'primeng/message';
import { finalize } from 'rxjs';
import { ApiFailure, describeFailure, messages } from '@core/http/api-failure';
import { buildForm, validateFields } from '@shared/forms/field';
import { FieldControl } from '@shared/forms/components/field-control';
import { emailField } from '@shared/forms/fields';
import { AccessCard } from '@features/access/components/access-card';

@Component({
  selector: 'app-forgot-password-page',
  imports: [ReactiveFormsModule, ButtonModule, MessageModule, FieldControl, AccessCard],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<app-access-card
    heading="Recuperar contraseña"
    summary="Escribe el correo de tu cuenta y te enviaremos un enlace para crear una nueva."
  >
    @if (sent()) {
      <p-message severity="success" role="status">{{ messages.recoveryRequested }}</p-message>
    } @else {
      <form [formGroup]="form" (ngSubmit)="submit()" class="flex flex-column gap-3" novalidate>
        <app-field-control [field]="email" [control]="form.controls[email.key]" />
        @if (error()) {
          <p-message severity="error" role="alert">{{ error() }}</p-message>
        }
        <button pButton type="submit" [disabled]="busy()">
          {{ busy() ? 'Enviando…' : 'Enviar enlace' }}
        </button>
      </form>
    }
  </app-access-card>`,
})
export class ForgotPasswordPage {
  private readonly api = inject(AuthenticationService);
  protected readonly messages = messages;
  protected readonly email = emailField;
  readonly form = buildForm([emailField]);
  readonly busy = signal(false);
  readonly sent = signal(false);
  readonly error = signal('');

  submit() {
    if (this.busy() || !validateFields(this.form, [emailField])) return;
    this.busy.set(true);
    this.error.set('');
    this.api
      .requestPasswordReset({ email: String(this.form.controls[emailField.key].value) })
      .pipe(finalize(() => this.busy.set(false)))
      .subscribe({
        next: () => this.sent.set(true),
        error: (failure: ApiFailure) => this.error.set(describeFailure(failure)),
      });
  }
}
