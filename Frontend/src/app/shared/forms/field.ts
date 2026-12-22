import { FormControl, FormRecord, ValidatorFn, Validators } from '@angular/forms';
import { Observable } from 'rxjs';
import { Option } from '@shared/formatting/labels';

export type FormValue = Record<string, string | number | null>;
export type FieldKind = 'text' | 'choice' | 'lookup' | 'money' | 'number' | 'date' | 'password';

export interface Field {
  key: string;
  label: string;
  kind: FieldKind;
  /** Shown before the person writes and again when the value is not valid. */
  hint?: string;
  /** Replaces the hint for rules that only matter when they are broken. */
  error?: string;
  placeholder?: string;
  validators?: readonly ValidatorFn[];
  /** Two half fields share a row from tablet width. */
  half?: boolean;
  autocomplete?: string;
  inputmode?: 'text' | 'numeric' | 'tel' | 'email';
  /** Also draws a counter, for texts with a minimum length. */
  maxLength?: number;
  options?: Option[];
  /** Finds records by name, so nobody types an identifier. */
  lookup?: (term: string, form: FormValue) => Observable<Option[]>;
  /** The options depend on this other field and reload when it changes. */
  dependsOn?: string;
}

export interface FieldGroup {
  title?: string;
  description?: string;
  fields: Field[];
}

export type RecordFormGroup = FormRecord<FormControl<string | number | null>>;

const NUMERIC: FieldKind[] = ['money', 'number', 'lookup'];

export function buildForm(fields: Field[], initial: object = {}): RecordFormGroup {
  const values = initial as FormValue;
  const form: RecordFormGroup = new FormRecord({});
  for (const field of fields) {
    const fallback = NUMERIC.includes(field.kind) ? null : (field.options?.[0].value ?? '');
    form.addControl(
      field.key,
      new FormControl<string | number | null>(values[field.key] ?? fallback, {
        validators: [Validators.required, ...(field.validators ?? [])],
      }),
    );
  }
  return form;
}

/** Marks the fields that only the server could reject. */
export function markRejected(form: RecordFormGroup, keys: string[]) {
  for (const key of keys) {
    form.controls[key]?.setErrors({ rejected: true });
    form.controls[key]?.markAsTouched();
  }
}

/** Shows the errors of these fields and moves to the first one. Returns whether all are valid. */
export function validateFields(form: RecordFormGroup, fields: Field[]): boolean {
  const invalid = fields.filter(({ key }) => {
    form.controls[key].markAsTouched();
    return form.controls[key].invalid;
  });
  if (invalid.length) document.getElementById(invalid[0].key)?.focus();
  return !invalid.length;
}
