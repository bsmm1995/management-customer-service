import {
  ChangeDetectionStrategy,
  Component,
  computed,
  DestroyRef,
  inject,
  input,
  output,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ButtonModule } from 'primeng/button';
import { MessageModule } from 'primeng/message';
import { catchError, concatMap, finalize, from, map, of, toArray } from 'rxjs';
import { buildForm } from '@shared/forms/field';
import { fieldsOf, RecordAction } from '@shared/records/models/record-action';

const MAX_BYTES = 1_000_000;
const MAX_ROWS = 500;
/** The first data row of a file is line two, after the header. */
const FIRST_LINE = 2;

type CsvRow = Record<string, string>;

@Component({
  selector: 'app-csv-import',
  imports: [ButtonModule, MessageModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './csv-import.html',
})
export class CsvImport {
  readonly action = input.required<RecordAction>();
  readonly imported = output<void>();
  protected readonly saving = signal(false);
  protected readonly report = signal<{
    severity: 'success' | 'warn' | 'error';
    text: string;
  } | null>(null);
  protected readonly fields = computed(() => fieldsOf(this.action()));
  protected readonly header = computed(() =>
    this.fields()
      .map((field) => field.key)
      .join(','),
  );
  protected readonly choices = computed(() => this.fields().filter((field) => field.options));
  private readonly destroy = inject(DestroyRef);

  protected valuesOf = (options: { value: unknown }[] = []) =>
    options.map((option) => option.value).join(', ');

  async upload(input: HTMLInputElement) {
    const file = input.files?.[0];
    input.value = '';
    if (!file || this.saving()) return;
    this.report.set(null);
    if (file.size > MAX_BYTES || !file.name.toLowerCase().endsWith('.csv')) {
      this.reject('Selecciona un archivo CSV de hasta 1 MB.');
      return;
    }
    this.saving.set(true);
    const rows = await this.parse(file);
    if (!rows) {
      this.reject(`Revisa el encabezado y el límite de ${MAX_ROWS} filas.`);
      return;
    }
    const invalid = rows.findIndex((row) => !this.isValid(row));
    if (invalid === -1) this.send(rows);
    else this.reject(`Revisa la fila ${invalid + FIRST_LINE}. No se registró ninguna.`);
  }

  private async parse(file: File): Promise<CsvRow[] | null> {
    const { default: csv } = await import('papaparse');
    const { data, errors, meta } = csv.parse<CsvRow>(await file.text(), {
      header: true,
      skipEmptyLines: 'greedy',
      preview: MAX_ROWS + 1,
    });
    const accepted = !errors.length && data.length > 0 && data.length <= MAX_ROWS;
    return accepted && meta.fields?.join(',') === this.header() ? data : null;
  }

  private isValid(row: CsvRow): boolean {
    return (
      buildForm(this.fields(), row).valid &&
      this.choices().every(({ key, options }) => options!.some(({ value }) => value === row[key]))
    );
  }

  private send(rows: CsvRow[]) {
    from(rows)
      .pipe(
        concatMap((row, index) =>
          this.action()
            .run(row)
            .pipe(
              map(() => 0),
              catchError(() => of(index + FIRST_LINE)),
            ),
        ),
        toArray(),
        takeUntilDestroyed(this.destroy),
        finalize(() => this.saving.set(false)),
      )
      .subscribe((lines) => {
        const rejected = lines.filter(Boolean);
        this.report.set({
          severity: rejected.length ? 'warn' : 'success',
          text:
            `Filas registradas: ${lines.length - rejected.length}.` +
            (rejected.length ? ` Revisa las filas ${rejected.join(', ')}.` : ''),
        });
        this.imported.emit();
      });
  }

  private reject(text: string) {
    this.saving.set(false);
    this.report.set({ severity: 'error', text });
  }
}
