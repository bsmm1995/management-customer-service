import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  inject,
  input,
  OnInit,
  output,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { FormsModule } from '@angular/forms';
import {
  catchError,
  debounceTime,
  distinctUntilChanged,
  map,
  Observable,
  of,
  Subject,
  switchMap,
} from 'rxjs';
import { CustomersService } from '../../api/api/customers.service';
import { ApiError, describeError, messages } from '../messages';
import { SessionStore } from '../session';
import { columns, display, isNumeric, isTag, severity } from './columns';
import { CsvImport } from './csv-import';
import { labels, Row } from './fields';
import { Action, Operations, ResultPage } from './operations';
import { RecordForm } from './record-form';

const placeholders: Record<string, string> = {
  customers: 'Nombre o identificación',
  contracts: 'Número de contrato',
  payments: 'Número de contrato',
  tickets: 'Código de turno',
};

@Component({
  selector: 'app-desk',
  imports: [
    FormsModule,
    ButtonModule,
    InputTextModule,
    MessageModule,
    SelectModule,
    TableModule,
    TagModule,
    CsvImport,
    RecordForm,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './desk.html',
})
export class Desk implements OnInit {
  private readonly operations = inject(Operations);
  private readonly customers = inject(CustomersService);
  private readonly destroy = inject(DestroyRef);
  private readonly requests = new Subject<void>();
  private readonly profile = inject(SessionStore).profile();
  readonly section = input.required<string>();
  readonly changed = output<void>();
  readonly labels = labels;
  readonly display = display;
  readonly isTag = isTag;
  readonly isNumeric = isNumeric;
  readonly severity = severity;
  readonly stages = ['WAITING', 'IN_PROGRESS', 'COMPLETED'].map((value) => ({
    value,
    label: labels[value],
  }));
  readonly rows = signal<Row[]>([]);
  readonly total = signal(0);
  readonly first = signal(0);
  readonly size = signal(10);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly notice = signal('');
  readonly open = signal<{ action: Action; row?: Row } | null>(null);
  readonly importing = signal(false);
  readonly search = new Subject<string>();
  columns: string[] = [];
  create?: Action;
  placeholder = '';
  importable = false;
  stage: string | null = null;
  private term = '';

  ngOnInit() {
    const section = this.section();
    const role = this.profile?.role ?? '';
    this.columns = columns[section];
    this.placeholder = placeholders[section] ?? 'Buscar por nombre';
    this.create = this.operations.create(section, role);
    this.importable = section === 'customers' || (section === 'users' && role === 'ADMIN');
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
          return this.fetch().pipe(
            catchError((failure: ApiError) => {
              this.error.set(describeError(failure));
              return of({ data: [], meta: { pagination: null } });
            }),
          );
        }),
        takeUntilDestroyed(this.destroy),
      )
      .subscribe(({ data, meta }) => {
        this.loading.set(false);
        this.rows.set(data as Row[]);
        this.total.set(meta.pagination?.totalElements ?? data.length);
      });
    this.go(0);
  }

  private fetch(): Observable<ResultPage> {
    if (this.section() === 'customers' && /^\d{10,13}$/.test(this.term))
      return this.customers
        .lookup({ identification: this.term })
        .pipe(map(({ data }) => ({ data: [data], meta: { pagination: null } })));
    const page = this.first() / this.size();
    return this.operations.list(
      this.section(),
      page,
      this.size(),
      this.term,
      this.stage ?? undefined,
    );
  }

  go(first: number, size = this.size()) {
    this.first.set(first);
    this.size.set(size);
    this.requests.next();
  }

  actions(row: Row) {
    return this.operations.actions(
      this.section(),
      this.profile?.role ?? '',
      this.profile?.id ?? 0,
      row,
    );
  }

  show(action: Action, row?: Row) {
    this.notice.set('');
    this.open.set({ action, row });
  }

  completed() {
    this.changed.emit();
    this.open.set(null);
    this.notice.set(messages.operationCompleted);
    this.go(this.first());
  }
}
