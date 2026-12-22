import { Observable } from 'rxjs';
import { FieldGroup, FormValue } from '@shared/forms/field';

export interface RecordAction {
  label: string;
  icon: string;
  /** Explains the consequence before the person confirms. */
  description?: string;
  groups?: FieldGroup[];
  initial?: object;
  /** Shows a summary that must be confirmed, for operations on contracts and money. */
  review?: boolean;
  danger?: boolean;
  run: (value: FormValue) => Observable<unknown>;
}

export const editing = { label: 'Editar', icon: 'pi pi-pencil' };
export const removal = { label: 'Dar de baja', icon: 'pi pi-trash', danger: true };

/** Ties the values collected by the form to the request type that the operation expects. */
export function recordAction<T extends object>(
  definition: Omit<RecordAction, 'run' | 'initial'> & {
    initial?: Partial<T>;
    run: (value: T) => Observable<unknown>;
  },
): RecordAction {
  return { ...definition, run: (value) => definition.run(value as T) };
}

export const fieldsOf = (action: RecordAction) => (action.groups ?? []).flatMap((g) => g.fields);
