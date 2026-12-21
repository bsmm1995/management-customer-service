import { ChangeDetectionStrategy, Component, DestroyRef, inject, Input, OnInit, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  catchError,
  concatMap,
  debounceTime,
  distinctUntilChanged,
  finalize,
  from,
  map,
  of,
  Subject,
  switchMap,
  toArray,
} from 'rxjs';

import { ButtonModule } from 'primeng/button';
import { IdentityService } from '../../api/api/identity.service';
import { CustomersService } from '../../api/api/customers.service';
import { SessionStore } from '../session';
import { Action, Operations, ResultPage } from './operations';
import { buildForm, inputType, hints, labels, options, Row } from './fields';

@Component({
  selector: 'app-desk',
  imports: [ReactiveFormsModule, ButtonModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './desk.html',
})
export class Desk implements OnInit {
  private readonly operations = inject(Operations);
  private readonly identity = inject(IdentityService);
  private readonly customers = inject(CustomersService);
  private readonly destroy = inject(DestroyRef);
  readonly role = inject(SessionStore).profile()?.role ?? '';
  @Input({ required: true }) section = '';
  readonly labels = labels;
  readonly options = options;
  readonly hints = hints;
  readonly inputType = inputType;
  readonly rows = signal<Row[]>([]);
  readonly columns = signal<string[]>([]);
  readonly pagination = signal<ResultPage['meta']['pagination'] | null>(null);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly notice = signal('');
  readonly metrics = signal<Row>({});
  readonly search = new Subject<string>();
  private readonly requests = new Subject<void>();
  page = 0;
  term = '';
  stage = '';
  from = '';
  to = '';
  action?: Action;
  selected?: Row;
  create?: Action;
  form = buildForm([]);

  ngOnInit() {
    this.create = this.operations.create(this.section, this.role);
    this.search
      .pipe(debounceTime(300), distinctUntilChanged(), takeUntilDestroyed(this.destroy))
      .subscribe((value) => {
        this.term = value.trim();
        this.go(0);
      });
    this.requests
      .pipe(
        switchMap(() => {
          this.loading.set(true);
          this.error.set('');
          if (this.section === 'dashboard')
            return this.identity.dashboard(this.from || undefined, this.to || undefined).pipe(
              map((result) => ({ metrics: result.data })),
              catchError((err) => this.failed(err)),
            );
          if (this.section === 'customers' && /^\d{10,13}$/.test(this.term))
            return this.customers.lookup({ identification: this.term }).pipe(
              map((result) => ({ data: [result.data], meta: { pagination: null } })),
              catchError((err) => this.failed(err)),
            );
          return this.operations
            .list(this.section, this.page, this.term, this.stage)
            .pipe(catchError((err) => this.failed(err)));
        }),
        takeUntilDestroyed(this.destroy),
      )
      .subscribe((result) => {
        this.loading.set(false);
        if (!result) {
          this.rows.set([]);
          this.pagination.set(null);
          this.metrics.set({});
          return;
        }
        if ('metrics' in result) {
          this.metrics.set({ ...result.metrics });
          this.columns.set(Object.keys(result.metrics));
          return;
        }
        this.rows.set(result.data as Row[]);
        this.columns.set(Object.keys(result.data[0] ?? {}));
        this.pagination.set(result.meta.pagination);
      });
    this.go(0);
  }

  go(index: number) {
    this.page = index;
    this.requests.next();
  }
  actions(row: Row) {
    return this.operations.actions(this.section, this.role, row);
  }
  show(action: Action, row?: Row) {
    this.selected = row;
    this.form = buildForm(action.fields, row);
    this.error.set('');
    this.notice.set('');
    this.action = action;
  }
  display(key: string, value: Row[string]) {
    return ['status', 'type', 'role', 'occupied', 'name'].includes(key)
      ? (labels[String(value)] ?? value)
      : value;
  }
  save() {
    if (!this.action || this.saving()) return;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.action
      .run(this.form.getRawValue())
      .pipe(
        takeUntilDestroyed(this.destroy),
        finalize(() => this.saving.set(false)),
      )
      .subscribe({
        next: () => {
          this.action = undefined;
          this.notice.set('Operación completada.');
          this.go(this.page);
        },
        error: (err) => this.failed(err),
      });
  }
  private failed(err: { status: number; error?: { error?: { code?: string } } }) {
    const messages: Record<string, string> = {
      CASH_REGISTER_CAPACITY_EXCEEDED: 'La caja ya tiene dos cajeros.',
      CASH_REGISTER_ALREADY_IN_USE: 'La caja está en uso.',
      CONTRACT_REQUIRED: 'El cliente necesita un contrato vigente.',
      TICKET_MISMATCH: 'Comprueba el trámite, la caja, el cliente y el turno.',
      SAME_SERVICE: 'Selecciona un plan diferente.',
      INVALID_END_DATE: 'La fecha de fin debe ser posterior a hoy.',
      SERVICE_IN_PROGRESS: 'Finaliza la atención antes de cerrar la caja.',
    };
    const fallback: Record<number, string> = {
      400: 'Revisa los campos ingresados.',
      403: 'No tienes permisos para esta acción.',
      404: 'No se encontró un registro disponible.',
      409: 'El registro está duplicado o cambió de estado.',
    };
    this.error.set(
      messages[err.error?.error?.code ?? ''] ?? fallback[err.status] ?? 'No se pudo completar la operación.',
    );
    return of(null);
  }

  async upload(input: HTMLInputElement) {
    const file = input.files?.[0],
      action = this.create;
    input.value = '';
    if (!file || !action || this.saving()) return;
    this.error.set('');
    this.notice.set('');
    if (file.size > 1_000_000 || !file.name.toLowerCase().endsWith('.csv')) {
      this.error.set('Selecciona un CSV de hasta 1 MB.');
      return;
    }
    this.saving.set(true);
    try {
      const csv = (await import('papaparse')).default;
      const result = csv.parse<Record<string, string>>(await file.text(), {
        header: true,
        skipEmptyLines: 'greedy',
        preview: 501,
      });
      if (
        result.errors.length ||
        !result.data.length ||
        result.data.length > 500 ||
        result.meta.fields?.join(',') !== action.fields.join(',')
      )
        throw new Error('Invalid CSV');
      const invalid = result.data.findIndex(
        (row) =>
          buildForm(action.fields, row).invalid ||
          action.fields.some((key) => !row[key] || (options[key] && !options[key].includes(row[key]))),
      );
      if (invalid !== -1) {
        this.error.set('Revisa la fila ' + (invalid + 2) + '.');
        this.saving.set(false);
        return;
      }
      from(result.data)
        .pipe(
          concatMap((row, index) =>
            action.run(row).pipe(
              map(() => 0),
              catchError(() => of(index + 2)),
            ),
          ),
          toArray(),
          takeUntilDestroyed(this.destroy),
          finalize(() => this.saving.set(false)),
        )
        .subscribe((lines) => {
          const rejected = lines.filter(Boolean);
          this.notice.set(
            'Filas registradas: ' +
              (lines.length - rejected.length) +
              '.' +
              (rejected.length ? ' Revisa las filas ' + rejected.join(', ') + '.' : ''),
          );
          this.go(0);
        });
    } catch {
      this.saving.set(false);
      this.error.set('Revisa el encabezado y el límite de 500 filas del CSV.');
    }
  }
}
