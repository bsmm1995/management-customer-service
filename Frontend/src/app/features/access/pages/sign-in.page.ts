import { ChangeDetectionStrategy, Component, inject, input, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LoginRequest } from '@api/model/loginRequest';
import { ButtonModule } from 'primeng/button';
import { MessageModule } from 'primeng/message';
import { finalize } from 'rxjs';
import { ApiFailure, describeFailure, messages } from '@core/http/api-failure';
import { paths } from '@core/navigation/navigation';
import { SessionService } from '@core/session/session.service';
import { buildForm, Field, validateFields } from '@shared/forms/field';
import { FieldControl } from '@shared/forms/components/field-control';
import { usernameField } from '@shared/forms/fields';
import { TicketStub } from '@shared/ui/ticket-stub';

/** Existing passwords are not checked here, so the page never reveals the password rules. */
const currentPassword: Field = {
  key: 'password',
  label: 'Contraseña',
  kind: 'password',
  autocomplete: 'current-password',
};

@Component({
  selector: 'app-sign-in-page',
  imports: [ReactiveFormsModule, RouterLink, ButtonModule, MessageModule, FieldControl, TicketStub],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './sign-in.page.html',
})
export class SignInPage {
  /** Set by the interceptor when the server ended the session. */
  readonly expired = input<string>();
  private readonly router = inject(Router);
  private readonly sessions = inject(SessionService);
  protected readonly messages = messages;
  protected readonly paths = paths;
  protected readonly fields = [
    { ...usernameField, hint: undefined, validators: [] },
    currentPassword,
  ];
  readonly form = buildForm(this.fields);
  readonly busy = signal(false);
  readonly error = signal('');

  submit() {
    if (this.busy() || !validateFields(this.form, this.fields)) return;
    this.busy.set(true);
    this.error.set('');
    this.sessions
      .signIn(this.form.getRawValue() as unknown as LoginRequest)
      .pipe(finalize(() => this.busy.set(false)))
      .subscribe({
        next: () => void this.router.navigateByUrl(paths.home),
        error: (failure: ApiFailure) => this.error.set(describeFailure(failure)),
      });
  }
}
