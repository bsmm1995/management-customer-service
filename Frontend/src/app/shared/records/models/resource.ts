import { Observable } from 'rxjs';
import { Option, Status } from '@shared/formatting/labels';
import { RecordAction } from './record-action';

export interface Column<T> {
  header: string;
  value: (row: T) => string;
  status?: (row: T) => Status;
  /** Right aligned with tabular figures. */
  numeric?: boolean;
}

export interface PageRequest {
  page: number;
  size: number;
  search?: string;
  stage?: string;
}

export interface ResourcePage<T> {
  data: T[];
  meta: { timestamp: string; pagination: { totalElements: number } };
}

/** Everything that changes between two lists of records. The first column names the record. */
export interface Resource<T extends { id: string }> {
  searchLabel: string;
  empty: { title: string; hint: string };
  columns: Column<T>[];
  load: (request: PageRequest) => Observable<ResourcePage<T>>;
  stages?: Option<string>[];
  create?: RecordAction;
  importable?: boolean;
  actions?: (row: T) => RecordAction[];
}
