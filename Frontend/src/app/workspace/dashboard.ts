import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  inject,
  OnInit,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { DatePickerModule } from 'primeng/datepicker';
import { MessageModule } from 'primeng/message';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import { catchError, EMPTY, forkJoin, Subject, switchMap } from 'rxjs';
import { IdentityService } from '../../api/api/identity.service';
import { QueueService } from '../../api/api/queue.service';
import { Activity } from '../../api/model/activity';
import { Metrics } from '../../api/model/metrics';
import { ApiError, describeError } from '../messages';
import { labels } from './fields';
import { MetricCard } from './metric-card';

type Group = Parameters<QueueService['activity']>[0];

@Component({
  selector: 'app-dashboard',
  imports: [
    FormsModule,
    ButtonModule,
    DatePickerModule,
    MessageModule,
    SelectModule,
    TableModule,
    MetricCard,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './dashboard.html',
})
export class Dashboard implements OnInit {
  private readonly identity = inject(IdentityService);
  private readonly queue = inject(QueueService);
  private readonly destroy = inject(DestroyRef);
  private readonly requests = new Subject<void>();
  readonly labels = labels;
  readonly size = 10;
  readonly accounts: (keyof Metrics)[] = ['active', 'inactive', 'blocked'];
  readonly work: (keyof Metrics)[] = ['attended', 'registers', 'cashiers', 'managers'];
  readonly groups: { value: Group; label: string }[] = [
    { value: 'REGISTER', label: labels['registers'] },
    { value: 'CASHIER', label: labels['cashiers'] },
    { value: 'MANAGER', label: labels['managers'] },
  ];
  readonly metrics = signal<Metrics | null>(null);
  readonly activity = signal<Activity[]>([]);
  readonly total = signal(0);
  readonly first = signal(0);
  readonly loading = signal(false);
  readonly error = signal('');
  group: Group = 'REGISTER';
  from: string | null = null;
  to: string | null = null;

  ngOnInit() {
    this.requests
      .pipe(
        switchMap(() => {
          this.loading.set(true);
          this.error.set('');
          const from = this.from || undefined;
          const to = this.to || undefined;
          return forkJoin({
            totals: this.identity.dashboard(from, to),
            detail: this.queue.activity(this.group, from, to, this.first() / this.size, this.size),
          }).pipe(
            catchError((failure: ApiError) => {
              this.loading.set(false);
              this.error.set(describeError(failure));
              return EMPTY;
            }),
          );
        }),
        takeUntilDestroyed(this.destroy),
      )
      .subscribe(({ totals, detail }) => {
        this.loading.set(false);
        this.metrics.set(totals.data);
        this.activity.set(detail.data);
        this.total.set(detail.meta.pagination.totalElements);
      });
    this.go(0);
  }

  go(first: number) {
    this.first.set(first);
    this.requests.next();
  }
}
