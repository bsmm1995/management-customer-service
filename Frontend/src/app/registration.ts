import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ReactiveFormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { PasswordModule } from 'primeng/password';
import { CustomersService } from '../api/api/customers.service';
import { messages } from './messages';
import { Registration } from '../api/model/registration';
import { buildForm, customerFields, hints, labels } from './workspace/fields';

@Component({
  selector: 'app-registration',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    ButtonModule,
    CardModule,
    InputTextModule,
    MessageModule,
    PasswordModule,
  ],
  template: `<main class="min-h-screen flex align-items-center justify-content-center p-3">
    <p-card class="w-full md:w-30rem">
      <h1 class="text-2xl m-0">Crear cuenta</h1>
      @if (done()) {
        <p-message severity="success" class="my-4 block">
          Tu cuenta y tu turno de contratación están registrados. Inicia sesión para consultar el
          turno.
        </p-message>
      } @else {
        <p>Al registrarte solicitarás un turno para contratar internet.</p>
        <form
          [formGroup]="form"
          (ngSubmit)="submit()"
          class="flex flex-column gap-3 my-4"
          novalidate
        >
          @for (key of fields; track key) {
            <div class="flex flex-column gap-2">
              <label [for]="key" class="font-semibold">{{ labels[key] }}</label>
              @if (key === 'password') {
                <p-password
                  [inputId]="key"
                  [formControlName]="key"
                  [feedback]="false"
                  [toggleMask]="true"
                  autocomplete="new-password"
                  class="w-full"
                  inputStyleClass="w-full"
                />
              } @else {
                <input pInputText [id]="key" [formControlName]="key" />
              }
              @if (form.controls[key].invalid && form.controls[key].touched) {
                <p-message severity="error" size="small" variant="simple">{{
                  hints[key] || messages.invalidField
                }}</p-message>
              }
            </div>
          }
          <button pButton type="submit" [disabled]="busy()">
            {{ busy() ? 'Registrando…' : 'Crear cuenta y solicitar turno' }}
          </button>
          @if (error()) {
            <p-message severity="error">{{ messages.registrationFailed }}</p-message>
          }
        </form>
      }
      <a routerLink="/login">Volver al inicio de sesión</a>
    </p-card>
  </main>`,
})
export class RegistrationPage {
  readonly fields = [...customerFields, 'username', 'password'];
  readonly form = buildForm(this.fields);
  readonly labels = labels;
  readonly hints = hints;
  readonly messages = messages;
  readonly busy = signal(false);
  readonly done = signal(false);
  readonly error = signal(false);
  private readonly api = inject(CustomersService);
  submit() {
    this.form.markAllAsTouched();
    if (this.busy() || this.form.invalid) return;
    this.busy.set(true);
    this.api.register(this.form.getRawValue() as unknown as Registration).subscribe({
      next: () => this.done.set(true),
      error: () => {
        this.busy.set(false);
        this.error.set(true);
      },
    });
  }
}
