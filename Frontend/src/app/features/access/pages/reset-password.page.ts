import { DOCUMENT } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { AuthenticationService } from '@api/api/authentication.service';
import { ButtonModule } from 'primeng/button';
import { MessageModule } from 'primeng/message';
import { finalize } from 'rxjs';
import { ApiFailure, describeFailure, messages } from '@core/http/api-failure';
import { buildForm, Field, validateFields } from '@shared/forms/field';
import { FieldControl } from '@shared/forms/components/field-control';
import { newPasswordField } from '@shared/forms/fields';
import { AccessCard } from '@features/access/components/access-card';

const TOKEN = /^[0-9a-f]{64}$/;

const confirmation: Field = {
  key: 'confirmation',
  label: 'Confirma la contraseña',
  kind: 'password',
  autocomplete: 'new-password',
};

@Component({
  selector: 'app-reset-password-page',
  imports: [ReactiveFormsModule, ButtonModule, MessageModule, FieldControl, AccessCard],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<app-access-card
    heading="Nueva contraseña"
    summary="Al guardarla se cerrarán las sesiones abiertas en otros dispositivos."
  >
    @if (done()) {
      <p-message severity="success" role="status">{{ messages.passwordUpdated }}</p-message>
    } @else if (!token) {
      <p-message severity="error" role="alert">{{ messages.resetLinkMalformed }}</p-message>
    } @else {
      <form [formGroup]="form" (ngSubmit)="submit()" class="flex flex-column gap-3" novalidate>
        @for (field of fields; track field.key) {
          <app-field-control [field]="field" [control]="form.controls[field.key]" />
        }
        @if (error()) {
          <p-message severity="error" role="alert">{{ error() }}</p-message>
        }
        <button pButton type="submit" [disabled]="busy()">
          {{ busy() ? 'Guardando…' : 'Guardar contraseña' }}
        </button>
      </form>
    }
  </app-access-card>`,
})
export class ResetPasswordPage {
  private readonly api = inject(AuthenticationService);
  protected readonly messages = messages;
  protected readonly fields = [newPasswordField, confirmation];
  readonly token = this.takeToken();
  readonly form = buildForm(this.fields);
  readonly busy = signal(false);
  readonly done = signal(false);
  readonly error = signal('');

  submit() {
    if (this.busy() || !validateFields(this.form, this.fields)) return;
    const password = String(this.form.controls[newPasswordField.key].value);
    if (password !== this.form.controls[confirmation.key].value) {
      this.error.set(messages.passwordMismatch);
      return;
    }
    this.busy.set(true);
    this.error.set('');
    this.api
      .resetPassword({ token: this.token, password })
      .pipe(finalize(() => this.busy.set(false)))
      .subscribe({
        next: () => this.done.set(true),
        error: (failure: ApiFailure) => this.error.set(describeFailure(failure)),
      });
  }

  /** Browsers do not send the URL fragment to the server. It is removed from the address bar once read. */
  private takeToken(): string {
    const { location, history } = inject(DOCUMENT).defaultView ?? window;
    const token = location.hash.slice(1);
    if (token) history.replaceState(history.state, '', location.pathname);
    return TOKEN.test(token) ? token : '';
  }
}
