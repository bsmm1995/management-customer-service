import {
  ChangeDetectionStrategy,
  Component,
  computed,
  DestroyRef,
  inject,
  input,
  OnInit,
  output,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ReactiveFormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { DatePickerModule } from 'primeng/datepicker';
import { DialogModule } from 'primeng/dialog';
import { InputNumberModule } from 'primeng/inputnumber';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { PasswordModule } from 'primeng/password';
import { SelectModule } from 'primeng/select';
import {
  catchError,
  debounceTime,
  finalize,
  groupBy,
  map,
  mergeMap,
  of,
  Subject,
  switchMap,
} from 'rxjs';
import { ApiError, describeError, messages } from '../messages';
import { display } from './columns';
import { buildForm, fieldKind, hints, labels, options, Row } from './fields';
import { Choice, Lookups } from './lookups';
import { Action } from './operations';

@Component({
  selector: 'app-record-form',
  imports: [
    ReactiveFormsModule,
    ButtonModule,
    DatePickerModule,
    DialogModule,
    InputNumberModule,
    InputTextModule,
    MessageModule,
    PasswordModule,
    SelectModule,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './record-form.html',
})
export class RecordForm implements OnInit {
  readonly action = input.required<Action>();
  readonly row = input<Row>({});
  readonly completed = output<void>();
  readonly dismissed = output<void>();
  private readonly lookups = inject(Lookups);
  private readonly destroy = inject(DestroyRef);
  private readonly searches = new Subject<{ field: string; term: string }>();
  readonly labels = labels;
  readonly hints = hints;
  readonly messages = messages;
  readonly kind = fieldKind;
  readonly tomorrow = new Date(Date.now() + 86_400_000);
  readonly choices = signal<Record<string, Choice[]>>({});
  readonly saving = signal(false);
  readonly reviewing = signal(false);
  readonly error = signal('');
  readonly subject = computed(() => {
    const row = this.row();
    return String(
      row['code'] ?? row['username'] ?? row['name'] ?? row['identification'] ?? row['id'] ?? '',
    );
  });
  form = buildForm([]);

  ngOnInit() {
    this.form = buildForm(this.action().fields, this.row());
    this.searches
      .pipe(
        groupBy(({ field }) => field),
        mergeMap((searches) =>
          searches.pipe(
            debounceTime(200),
            switchMap(({ field, term }) =>
              this.lookups.find(field, term, this.row(), this.form.getRawValue()).pipe(
                map((found) => ({ field, found })),
                catchError((failure: ApiError) => {
                  this.error.set(describeError(failure));
                  return of({ field, found: [] });
                }),
              ),
            ),
          ),
        ),
        takeUntilDestroyed(this.destroy),
      )
      .subscribe(({ field, found }) => this.choices.update((all) => ({ ...all, [field]: found })));
    for (const field of this.action().fields) if (fieldKind(field) === 'lookup') this.find(field);
    this.form.controls['registerId']?.valueChanges
      .pipe(takeUntilDestroyed(this.destroy))
      .subscribe(() => {
        this.form.controls['cashierId'].reset();
        this.find('cashierId');
      });
  }

  find(field: string, term = '') {
    this.searches.next({ field, term: term.trim() });
  }

  staticChoices(key: string) {
    return options[key].map((value) => ({ value, label: labels[value] }));
  }

  summary(key: string) {
    const value = this.form.controls[key].value;
    if (fieldKind(key) === 'lookup')
      return this.choices()[key]?.find((choice) => choice.value === value)?.label ?? String(value);
    return display(key, { [key]: value });
  }

  save() {
    if (this.saving()) return;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    if (this.action().review && !this.reviewing()) {
      this.reviewing.set(true);
      return;
    }
    this.saving.set(true);
    this.error.set('');
    this.action()
      .run(this.form.getRawValue())
      .pipe(
        takeUntilDestroyed(this.destroy),
        finalize(() => this.saving.set(false)),
      )
      .subscribe({
        next: () => this.completed.emit(),
        error: (failure: ApiError) => {
          this.reviewing.set(false);
          this.error.set(describeError(failure));
        },
      });
  }

  back() {
    if (this.reviewing()) this.reviewing.set(false);
    else this.dismissed.emit();
  }
}
