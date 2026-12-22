import { ChangeDetectionStrategy, Component, computed, input, output } from '@angular/core';
import { PaginatorModule } from 'primeng/paginator';
import { formatMoment } from '@shared/formatting/format';
import { wideScreen } from './wide-screen';

export const PAGE_SIZES = [10, 25, 50];
export const DEFAULT_PAGE_SIZE = PAGE_SIZES[0];

export interface PageChange {
  first: number;
  size: number;
}

/** Closes every paginated list with the time its data was loaded and the page controls. */
@Component({
  selector: 'app-list-footer',
  imports: [PaginatorModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<div
    class="flex flex-column md:flex-row align-items-center md:justify-content-between column-gap-3 px-3 py-2 border-top-1 surface-border"
  >
    <span class="text-sm text-color-secondary tabular white-space-nowrap">
      Datos cargados: <time [attr.datetime]="loadedAt()">{{ moment() }}</time>
    </span>
    <p-paginator
      [first]="first()"
      [rows]="size()"
      [totalRecords]="total()"
      [rowsPerPageOptions]="wide() ? sizes : undefined"
      [showCurrentPageReport]="true"
      [showPageLinks]="wide()"
      currentPageReportTemplate="{first}–{last} de {totalRecords}"
      (onPageChange)="pageChange.emit({ first: $event.first ?? 0, size: $event.rows ?? size() })"
    />
  </div>`,
})
export class ListFooter {
  readonly first = input.required<number>();
  readonly size = input.required<number>();
  readonly total = input.required<number>();
  /** UTC instant of the response that holds the visible data. */
  readonly loadedAt = input.required<string>();
  readonly pageChange = output<PageChange>();
  protected readonly wide = wideScreen();
  protected readonly sizes = PAGE_SIZES;
  protected readonly moment = computed(() => formatMoment(this.loadedAt()));
}
