import {
  ChangeDetectionStrategy,
  Component,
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
import { messages } from '../messages';
import { buildForm, options } from './fields';
import { Action } from './operations';

@Component({
  selector: 'app-csv-import',
  imports: [ButtonModule, MessageModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<section class="surface-ground border-round p-3 mb-3 flex flex-column gap-2">
    <p class="m-0">Archivo CSV de hasta 500 filas con este encabezado:</p>
    <code class="text-sm overflow-auto">{{ action().fields.join(',') }}</code>
    @if (action().fields.includes('role')) {
      <p class="m-0">Roles admitidos: CASHIER y MANAGER.</p>
    }
    <input #file type="file" accept=".csv" hidden (change)="upload(file)" />
    <div>
      <button
        pButton
        type="button"
        severity="secondary"
        [disabled]="saving()"
        (click)="file.click()"
      >
        {{ saving() ? 'Procesando…' : 'Seleccionar archivo' }}
      </button>
    </div>
    @if (report(); as result) {
      <p-message [severity]="result.severity">{{ result.text }}</p-message>
    }
  </section>`,
})
export class CsvImport {
  readonly action = input.required<Action>();
  readonly imported = output<void>();
  readonly saving = signal(false);
  readonly report = signal<{ severity: 'success' | 'warn' | 'error'; text: string } | null>(null);
  private readonly destroy = inject(DestroyRef);

  private reject(text: string) {
    this.report.set({ severity: 'error', text });
  }

  async upload(input: HTMLInputElement) {
    const file = input.files?.[0],
      action = this.action();
    input.value = '';
    if (!file || this.saving()) return;
    this.report.set(null);
    if (file.size > 1_000_000 || !file.name.toLowerCase().endsWith('.csv')) {
      this.reject(messages.csvRejected);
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
          action.fields.some(
            (key) => !row[key] || (options[key] && !options[key].includes(row[key])),
          ),
      );
      if (invalid !== -1) {
        this.reject(`Revisa la fila ${invalid + 2}.`);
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
          this.report.set({
            severity: rejected.length ? 'warn' : 'success',
            text:
              `Filas registradas: ${lines.length - rejected.length}.` +
              (rejected.length ? ` Revisa las filas ${rejected.join(', ')}.` : ''),
          });
          this.imported.emit();
        });
    } catch {
      this.saving.set(false);
      this.reject(messages.csvMalformed);
    }
  }
}
