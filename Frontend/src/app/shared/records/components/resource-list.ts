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
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { IconFieldModule } from 'primeng/iconfield';
import { InputIconModule } from 'primeng/inputicon';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { SelectModule } from 'primeng/select';
import { SkeletonModule } from 'primeng/skeleton';
import { TableModule } from 'primeng/table';
import {
  catchError,
  debounceTime,
  distinctUntilChanged,
  EMPTY,
  map,
  Subject,
  switchMap,
} from 'rxjs';
import { ApiFailure, describeFailure, messages } from '@core/http/api-failure';
import { DEFAULT_PAGE_SIZE, ListFooter } from '@shared/ui/list-footer';
import { StatusTag } from '@shared/ui/status-tag';
import { wideScreen } from '@shared/ui/wide-screen';
import { FileImport } from './file-import';
import { RecordAction } from '@shared/records/models/record-action';
import { RecordForm } from './record-form';
import { Resource } from '@shared/records/models/resource';

const SEARCH_DELAY_MS = 300;

/** Searchable, paginated list with its operations. It is a table on wide screens and cards on the rest. */
@Component({
  selector: 'app-resource-list',
  imports: [
    FormsModule,
    ButtonModule,
    IconFieldModule,
    InputIconModule,
    InputTextModule,
    MessageModule,
    SelectModule,
    SkeletonModule,
    TableModule,
    FileImport,
    ListFooter,
    RecordForm,
    StatusTag,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './resource-list.html',
})
export class ResourceList<T extends { id: string }> implements OnInit {
  readonly resource = input.required<Resource<T>>();
  readonly changed = output<void>();
  private readonly destroy = inject(DestroyRef);
  private readonly requests = new Subject<void>();
  protected readonly search = new Subject<string>();
  protected readonly wide = wideScreen();
  protected readonly rows = signal<T[]>([]);
  protected readonly total = signal(0);
  protected readonly first = signal(0);
  protected readonly size = signal(DEFAULT_PAGE_SIZE);
  protected readonly loadedAt = signal('');
  protected readonly loading = signal(true);
  protected readonly loaded = signal(false);
  protected readonly error = signal('');
  protected readonly notice = signal('');
  protected readonly importing = signal(false);
  protected readonly open = signal<{ action: RecordAction; subject: string } | null>(null);
  protected readonly placeholders = Array.from({ length: 5 }, (_, index) => index);
  protected readonly items = computed(() =>
    this.rows().map((row) => ({ row, actions: this.resource().actions?.(row) ?? [] })),
  );
  protected readonly operable = computed(() => this.items().some(({ actions }) => actions.length));
  protected stage: string | null = null;
  private term = '';

  ngOnInit() {
    this.search
      .pipe(
        debounceTime(SEARCH_DELAY_MS),
        map((term) => term.trim()),
        distinctUntilChanged(),
        takeUntilDestroyed(this.destroy),
      )
      .subscribe((term) => {
        this.term = term;
        this.go(0);
      });
    this.requests
      .pipe(
        switchMap(() => this.load()),
        takeUntilDestroyed(this.destroy),
      )
      .subscribe(({ data, meta }) => {
        this.loading.set(false);
        this.loaded.set(true);
        this.rows.set(data);
        this.total.set(meta.pagination.totalElements);
        this.loadedAt.set(meta.timestamp);
        if (!data.length && this.first() > 0) this.go(this.first() - this.size());
      });
    this.go(0);
  }

  private load() {
    this.loading.set(true);
    this.error.set('');
    const request = {
      page: this.first() / this.size(),
      size: this.size(),
      search: this.term || undefined,
      stage: this.stage ?? undefined,
    };
    return this.resource()
      .load(request)
      .pipe(
        catchError((failure: ApiFailure) => {
          this.loading.set(false);
          this.error.set(describeFailure(failure));
          return EMPTY;
        }),
      );
  }

  go(first: number, size = this.size()) {
    this.first.set(Math.max(0, first));
    this.size.set(size);
    this.requests.next();
  }

  show(action: RecordAction, row?: T) {
    this.notice.set('');
    this.open.set({ action, subject: row ? this.resource().columns[0].value(row) : '' });
  }

  completed() {
    this.changed.emit();
    this.open.set(null);
    this.notice.set(messages.operationCompleted);
    this.go(this.first());
  }
}
