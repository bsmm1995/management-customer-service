import {
  ChangeDetectionStrategy,
  Component,
  computed,
  ElementRef,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CustomersService } from '@api/api/customers.service';
import { RegistrationRequest } from '@api/model/registrationRequest';
import { ButtonModule } from 'primeng/button';
import { MessageModule } from 'primeng/message';
import { finalize } from 'rxjs';
import { ApiFailure, describeFailure, rejectedFields } from '@core/http/api-failure';
import { paths } from '@core/navigation/navigation';
import { buildForm, FieldGroup, markRejected, validateFields } from '@shared/forms/field';
import { FieldControl } from '@shared/forms/components/field-control';
import { contactGroup, newPasswordField, personGroup, usernameField } from '@shared/forms/fields';
import { ticketStatuses, ticketTypeLabels } from '@shared/formatting/labels';
import { TicketStub } from '@shared/ui/ticket-stub';

const accessGroup: FieldGroup = {
  title: 'Acceso',
  description: 'Con estos datos entrarás a consultar tus turnos.',
  fields: [usernameField, newPasswordField],
};

@Component({
  selector: 'app-registration-page',
  imports: [ReactiveFormsModule, RouterLink, ButtonModule, MessageModule, FieldControl, TicketStub],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './registration.page.html',
})
export class RegistrationPage {
  private readonly api = inject(CustomersService);
  private readonly heading = viewChild<ElementRef<HTMLElement>>('heading');
  protected readonly steps: FieldGroup[] = [personGroup, contactGroup, accessGroup];
  protected readonly login = paths.login;
  protected readonly errand = ticketTypeLabels.SUBSCRIPTION;
  protected readonly waiting = ticketStatuses.WAITING;
  readonly form = buildForm(this.steps.flatMap((step) => step.fields));
  readonly step = signal(0);
  readonly busy = signal(false);
  readonly done = signal(false);
  readonly error = signal('');
  protected readonly current = computed(() => this.steps[this.step()]);
  protected readonly last = computed(() => this.step() === this.steps.length - 1);
  private readonly value = toSignal(this.form.valueChanges, { initialValue: this.form.value });
  protected readonly holder = computed(() => {
    const { firstName, lastName } = this.value();
    return [firstName, lastName].filter(Boolean).join(' ') || 'A tu nombre';
  });

  next() {
    if (this.busy() || !validateFields(this.form, this.current().fields)) return;
    if (this.last()) this.submit();
    else this.go(this.step() + 1);
  }

  go(step: number) {
    this.error.set('');
    this.step.set(step);
    this.heading()?.nativeElement.focus();
  }

  private submit() {
    this.busy.set(true);
    this.error.set('');
    this.api
      .registerCustomer(this.form.getRawValue() as unknown as RegistrationRequest)
      .pipe(finalize(() => this.busy.set(false)))
      .subscribe({
        next: () => this.done.set(true),
        error: (failure: ApiFailure) => this.reject(failure),
      });
  }

  /** Returns to the first step that holds a field rejected by the server. */
  private reject(failure: ApiFailure) {
    const rejected = rejectedFields(failure);
    const step = this.steps.findIndex(({ fields }) =>
      fields.some(({ key }) => rejected.includes(key)),
    );
    if (step >= 0) this.go(step);
    markRejected(this.form, rejected);
    this.error.set(
      failure.status === 409
        ? 'Ya existe una cuenta con esa identificación, correo o usuario.'
        : describeFailure(failure),
    );
  }
}
