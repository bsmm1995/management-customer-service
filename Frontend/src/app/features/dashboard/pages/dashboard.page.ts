import {
  ChangeDetectionStrategy,
  Component,
  computed,
  DestroyRef,
  inject,
  OnInit,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { DashboardService } from '@api/api/dashboard.service';
import { ActivityGroup } from '@api/model/activityGroup';
import { DashboardMetrics } from '@api/model/dashboardMetrics';
import { TicketActivity } from '@api/model/ticketActivity';
import { ButtonModule } from 'primeng/button';
import { DatePickerModule } from 'primeng/datepicker';
import { MessageModule } from 'primeng/message';
import { SelectModule } from 'primeng/select';
import { catchError, EMPTY, forkJoin, Subject, switchMap } from 'rxjs';
import { ApiFailure, describeFailure } from '@core/http/api-failure';
import { businessDay, formatNumber } from '@shared/formatting/format';
import { Option } from '@shared/formatting/labels';
import { DEFAULT_PAGE_SIZE, ListFooter } from '@shared/ui/list-footer';
import { Metric, MetricStrip } from '@shared/ui/metric-strip';
import { PageHeader } from '@shared/ui/page-header';

/** Days before today, which completes each period. */
const LAST_7_DAYS = 6;
const LAST_30_DAYS = 29;

@Component({
  selector: 'app-dashboard-page',
  imports: [
    FormsModule,
    ButtonModule,
    DatePickerModule,
    MessageModule,
    SelectModule,
    ListFooter,
    MetricStrip,
    PageHeader,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './dashboard.page.html',
})
export class DashboardPage implements OnInit {
  private readonly api = inject(DashboardService);
  private readonly destroy = inject(DestroyRef);
  private readonly requests = new Subject<void>();
  protected readonly format = formatNumber;
  protected readonly periods = [
    { label: 'Hoy', days: 0 },
    { label: 'Últimos 7 días', days: LAST_7_DAYS },
    { label: 'Últimos 30 días', days: LAST_30_DAYS },
  ];
  protected readonly groups: Option<ActivityGroup>[] = [
    { value: 'REGISTER', label: 'Por caja' },
    { value: 'CASHIER', label: 'Por cajero' },
    { value: 'MANAGER', label: 'Por gestor' },
  ];
  private readonly metrics = signal<DashboardMetrics | null>(null);
  protected readonly activity = signal<TicketActivity[]>([]);
  protected readonly total = signal(0);
  protected readonly first = signal(0);
  protected readonly size = signal(DEFAULT_PAGE_SIZE);
  protected readonly loadedAt = signal('');
  protected readonly loading = signal(false);
  protected readonly error = signal('');
  protected readonly work = computed<Metric[]>(() => {
    const metrics = this.metrics();
    return [
      { label: 'Turnos atendidos', value: metrics?.attended },
      { label: 'Cajas que atendieron', value: metrics?.registers },
      { label: 'Cajeros que atendieron', value: metrics?.cashiers },
      { label: 'Gestores que asignaron turnos', value: metrics?.managers },
    ];
  });
  protected readonly accounts = computed<Metric[]>(() => {
    const metrics = this.metrics();
    return [
      { label: 'Con sesión abierta', value: metrics?.active },
      { label: 'Sin sesión', value: metrics?.inactive },
      { label: 'Bloqueados', value: metrics?.blocked },
    ];
  });
  private readonly highest = computed(() =>
    Math.max(1, ...this.activity().map((row) => row.attended)),
  );
  protected group: ActivityGroup = 'REGISTER';
  protected from: string | null = null;
  protected to: string | null = null;

  ngOnInit() {
    this.requests
      .pipe(
        switchMap(() => this.load()),
        takeUntilDestroyed(this.destroy),
      )
      .subscribe(({ totals, detail }) => {
        this.loading.set(false);
        this.metrics.set(totals.data);
        this.activity.set(detail.data);
        this.total.set(detail.meta.pagination.totalElements);
        this.loadedAt.set(detail.meta.timestamp);
      });
    this.selectPeriod(0);
  }

  private load() {
    this.loading.set(true);
    this.error.set('');
    const from = this.from ?? undefined;
    const to = this.to ?? undefined;
    const page = this.first() / this.size();
    return forkJoin({
      totals: this.api.getDashboardMetrics(from, to),
      detail: this.api.listTicketActivity(this.group, from, to, page, this.size()),
    }).pipe(
      catchError((failure: ApiFailure) => {
        this.loading.set(false);
        this.error.set(describeFailure(failure));
        return EMPTY;
      }),
    );
  }

  selectPeriod(days: number) {
    this.from = businessDay(days);
    this.to = businessDay();
    this.go(0);
  }

  protected isSelected(days: number) {
    return this.from === businessDay(days) && this.to === businessDay();
  }

  protected share({ attended }: TicketActivity) {
    return (attended / this.highest()) * 100;
  }

  go(first: number, size = this.size()) {
    this.first.set(first);
    this.size.set(size);
    this.requests.next();
  }
}
