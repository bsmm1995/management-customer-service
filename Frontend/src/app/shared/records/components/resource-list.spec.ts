import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { nameField } from '@shared/forms/fields';
import { Resource } from '@shared/records/models/resource';
import { ResourceList } from './resource-list';

const timestamp = '2026-12-21T19:30:00Z';

interface Item {
  id: string;
  name: string;
}

const resource = (overrides: Partial<Resource<Item>> = {}): Resource<Item> => ({
  searchLabel: 'Buscar',
  empty: { title: 'Sin registros', hint: 'Crea el primero.' },
  columns: [{ header: 'Nombre', value: (item) => item.name }],
  load: () =>
    of({
      data: [{ id: 'register-1', name: 'Caja A01' }],
      meta: { timestamp, pagination: { totalElements: 1 } },
    }),
  ...overrides,
});

async function render(definition: Resource<Item>) {
  const fixture = TestBed.createComponent(ResourceList<Item>);
  fixture.componentRef.setInput('resource', definition);
  await fixture.whenStable();
  return fixture;
}

describe('resource list', () => {
  it('shows the records and the operations of each one', async () => {
    const actions = () => [{ label: 'Archivar', icon: 'pi pi-box', run: () => of(null) }];
    const text = (await render(resource({ actions }))).nativeElement.textContent;
    expect(text).toContain('Caja A01');
    expect(text).toContain('Archivar');
    expect(text).toContain('1–1 de 1');
    expect(text).toContain('Datos cargados');
  });

  it('explains an empty list', async () => {
    const load = () => of({ data: [], meta: { timestamp, pagination: { totalElements: 0 } } });
    const text = (await render(resource({ load }))).nativeElement.textContent;
    expect(text).toContain('Sin registros');
  });

  it('offers a retry when the request fails', async () => {
    let attempts = 0;
    const load = () => {
      attempts++;
      return throwError(() => ({ status: 503 }));
    };
    const { nativeElement } = await render(resource({ load }));
    const retry = [...nativeElement.querySelectorAll('button')].find((button) =>
      button.textContent.includes('Reintentar'),
    );
    retry.click();
    expect(attempts).toBe(2);
  });

  it('requires a review before an operation on contracts or money', async () => {
    let saved = 0;
    const create = {
      label: 'Registrar',
      icon: 'pi pi-plus',
      review: true,
      groups: [{ fields: [nameField] }],
      initial: { name: 'Caja B02' },
      run: () => of(saved++),
    };
    const fixture = await render(resource({ create }));
    fixture.componentInstance.show(create);
    await fixture.whenStable();
    const submit = async () => {
      document.querySelector('p-dialog form')!.dispatchEvent(new Event('submit'));
      await fixture.whenStable();
    };
    await submit();
    expect(saved).toBe(0);
    expect(document.querySelector('p-dialog dl')?.textContent).toContain('Caja B02');
    await submit();
    expect(saved).toBe(1);
  });
});
