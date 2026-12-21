import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ReactiveFormsModule } from '@angular/forms';
import { CustomersService } from '../api/api/customers.service';
import { Registration } from '../api/model/registration';
import { buildForm, customerFields, labels, hints, inputType } from './workspace/fields';

@Component({
  selector: 'app-registration',
  imports: [ReactiveFormsModule, RouterLink],
  template: `<main class="auth-shell">
    <section class="card">
      <h1>Crear cuenta</h1>
      @if (done()) {
        <p role="status">
          Tu cuenta y tu turno de contratación están registrados. Inicia sesión para consultar el turno.
        </p>
      } @else {
        <p>Al registrarte solicitarás un turno para contratar internet.</p>
        <form [formGroup]="form" (ngSubmit)="submit()">
          @for (key of fields; track key) {
            <label>{{ labels[key] }}<input [formControlName]="key" [type]="inputType(key)" /></label>
            @if (form.controls[key].invalid && form.controls[key].touched) {
              <small>{{ hints[key] || 'Revisa este campo.' }}</small>
            }
          }
          <button [disabled]="busy()">
            {{ busy() ? 'Registrando…' : 'Crear cuenta y solicitar turno' }}
          </button>
          @if (error()) {
            <p class="error" role="alert">No se pudo registrar la cuenta. Comprueba los datos.</p>
          }
        </form>
      }
      <a routerLink="/login">Volver al inicio de sesión</a>
    </section>
  </main>`,
})
export class RegistrationPage {
  readonly fields = [...customerFields, 'username', 'password'];
  readonly form = buildForm(this.fields);
  readonly labels = labels;
  readonly inputType = inputType;
  readonly hints = hints;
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
