import { ChangeDetectionStrategy, Component, computed, input, output } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { DatePickerModule } from 'primeng/datepicker';
import { InputNumberModule } from 'primeng/inputnumber';
import { InputTextModule } from 'primeng/inputtext';
import { PasswordModule } from 'primeng/password';
import { SelectModule } from 'primeng/select';
import { messages } from '@core/http/api-failure';
import { DAY_MS } from '@shared/formatting/format';
import { Option } from '@shared/formatting/labels';
import { Field } from '@shared/forms/field';
import { passwordRules } from '@shared/forms/fields';

/** One labelled input with its help, counter and error, for every form of the application. */
@Component({
  selector: 'app-field-control',
  imports: [
    ReactiveFormsModule,
    DatePickerModule,
    InputNumberModule,
    InputTextModule,
    PasswordModule,
    SelectModule,
  ],
  // The state of a reactive control is not a signal, so touching it would not refresh an OnPush view.
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './field-control.html',
  host: { class: 'flex flex-column gap-2' },
})
export class FieldControl {
  readonly field = input.required<Field>();
  readonly control = input.required<FormControl<string | number | null>>();
  /** Undefined while the options of a lookup are loading. */
  readonly options = input<Option[]>();
  readonly searched = output<string>();
  protected readonly tomorrow = new Date(Date.now() + DAY_MS);
  protected readonly labelId = computed(() => `${this.field().key}-label`);
  protected readonly helpId = computed(() => `${this.field().key}-help`);
  protected readonly choosesPassword = computed(
    () => this.field().autocomplete === 'new-password' && !!this.field().validators?.length,
  );

  protected get invalid() {
    return this.control().touched && this.control().invalid;
  }

  protected get help() {
    if (!this.invalid) return this.field().hint ?? '';
    if (this.control().hasError('required')) return messages.requiredField;
    return this.field().error ?? this.field().hint ?? messages.invalidField;
  }

  protected get length() {
    return String(this.control().value ?? '').length;
  }

  protected get rules() {
    const value = String(this.control().value ?? '');
    return passwordRules.map(({ label, pattern }) => ({ label, met: pattern.test(value) }));
  }
}
