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
import { DialogModule } from 'primeng/dialog';
import { MessageModule } from 'primeng/message';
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
import { ApiFailure, describeFailure, rejectedFields } from '@core/http/api-failure';
import { buildForm, Field, markRejected, validateFields } from '@shared/forms/field';
import { FieldControl } from '@shared/forms/components/field-control';
import { EMPTY, formatDate, formatMoney, formatNumber } from '@shared/formatting/format';
import { Option } from '@shared/formatting/labels';
import { fieldsOf, RecordAction } from '@shared/records/models/record-action';

const LOOKUP_DELAY_MS = 200;
const WIDE_FORM_FIELDS = 3;

@Component({
  selector: 'app-record-form',
  imports: [ReactiveFormsModule, ButtonModule, DialogModule, MessageModule, FieldControl],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './record-form.html',
})
export class RecordForm implements OnInit {
  readonly action = input.required<RecordAction>();
  /** Names the record that will change. */
  readonly subject = input('');
  readonly completed = output<void>();
  readonly dismissed = output<void>();
  private readonly destroy = inject(DestroyRef);
  private readonly searches = new Subject<{ field: Field; term: string }>();
  protected readonly fields = computed(() => fieldsOf(this.action()));
  protected readonly wide = computed(() => this.fields().length > WIDE_FORM_FIELDS);
  protected readonly choices = signal<Record<string, Option[]>>({});
  protected readonly saving = signal(false);
  protected readonly reviewing = signal(false);
  protected readonly error = signal('');
  protected form = buildForm([]);

  ngOnInit() {
    this.form = buildForm(this.fields(), this.action().initial);
    this.searches
      .pipe(
        groupBy(({ field }) => field.key),
        mergeMap((searches) =>
          searches.pipe(
            debounceTime(LOOKUP_DELAY_MS),
            switchMap(({ field, term }) => this.lookup(field, term)),
          ),
        ),
        takeUntilDestroyed(this.destroy),
      )
      .subscribe(({ key, found }) => this.choices.update((all) => ({ ...all, [key]: found })));
    for (const field of this.fields()) {
      if (field.lookup) this.find(field);
      if (field.dependsOn) this.followParent(field, field.dependsOn);
    }
  }

  private lookup(field: Field, term: string) {
    return (field.lookup?.(term, this.form.getRawValue()) ?? of<Option[]>([])).pipe(
      catchError((failure: ApiFailure) => {
        this.error.set(describeFailure(failure));
        return of<Option[]>([]);
      }),
      map((found) => ({ key: field.key, found })),
    );
  }

  private followParent(field: Field, parent: string) {
    this.form.controls[parent].valueChanges.pipe(takeUntilDestroyed(this.destroy)).subscribe(() => {
      this.form.controls[field.key].reset();
      this.find(field);
    });
  }

  find(field: Field, term = '') {
    this.searches.next({ field, term: term.trim() });
  }

  protected summary({ key, kind, options }: Field): string {
    const value = this.form.controls[key].value;
    if (value === null || value === '') return EMPTY;
    switch (kind) {
      case 'money':
        return formatMoney(Number(value));
      case 'number':
        return formatNumber(Number(value));
      case 'date':
        return formatDate(String(value));
      default:
        return (
          (options ?? this.choices()[key])?.find((option) => option.value === value)?.label ??
          String(value)
        );
    }
  }

  protected get submitLabel() {
    if (this.saving()) return 'Procesando…';
    if (this.action().review && !this.reviewing()) return 'Revisar';
    return this.fields().length && !this.action().review ? 'Guardar' : 'Confirmar';
  }

  save() {
    if (this.saving()) return;
    if (!validateFields(this.form, this.fields())) return;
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
        error: (failure: ApiFailure) => {
          this.reviewing.set(false);
          this.error.set(describeFailure(failure));
          markRejected(this.form, rejectedFields(failure));
        },
      });
  }

  back() {
    if (this.reviewing()) this.reviewing.set(false);
    else this.dismissed.emit();
  }
}
