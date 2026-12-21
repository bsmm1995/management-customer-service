import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { display } from './columns';
import { Lookups } from './lookups';
import { Operations } from './operations';

describe('counter operations', () => {
  let operations: Operations;
  let http: HttpTestingController;
  const cashiers = [{ id: 7, username: 'cashier7' }];
  const titles = (section: string, role: string, row: object) =>
    operations.actions(section, role, 7, { id: 1, cashiers, ...row }).map((action) => action.title);

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    operations = TestBed.inject(Operations);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('lets a cashier recover the register of an earlier session', () => {
    expect(titles('registers', 'CASHIER', { session: 'PREVIOUS' })).toEqual(['Retomar caja']);
    expect(titles('registers', 'CASHIER', { session: 'OCCUPIED' })).toEqual([]);
    expect(titles('registers', 'CASHIER', { session: 'AVAILABLE', cashiers: [] })).toEqual([]);
  });

  it('stops offering assignments when the register is full', () => {
    const full = [...cashiers, { id: 8, username: 'cashier8' }];
    expect(titles('registers', 'MANAGER', {})).toContain('Asignar cajero');
    expect(titles('registers', 'MANAGER', { cashiers: full })).not.toContain('Asignar cajero');
  });

  it('archives only closed contracts', () => {
    expect(titles('contracts', 'ADMIN', { status: 'CANCELLED' })).toEqual(['Archivar']);
    expect(titles('contracts', 'ADMIN', { status: 'ACTIVE' })).toEqual([]);
    expect(titles('contracts', 'CASHIER', { status: 'CANCELLED' })).toEqual([]);
  });

  it('keeps catalog changes for administrators', () => {
    for (const section of ['services', 'methods', 'registers']) {
      expect(operations.create(section, 'ADMIN')).toBeDefined();
      expect(operations.create(section, 'CASHIER')).toBeUndefined();
    }
  });

  it('offers only current contracts of the attended customer', () => {
    let labels: string[] = [];
    TestBed.inject(Lookups)
      .find('contractId', '', { customerId: 5 }, {})
      .subscribe((found) => (labels = found.map((choice) => choice.label)));
    const request = http.expectOne((r) => r.url.endsWith('/api/v1/contracts'));
    expect(request.request.params.get('customerId')).toBe('5');
    const contract = { serviceName: 'Fibra 100', methodName: 'Efectivo' };
    request.flush({
      data: [
        { ...contract, id: 2, status: 'RENEWED' },
        { ...contract, id: 1, status: 'REPLACED' },
      ],
    });
    expect(labels).toEqual(['N.º 2 · Fibra 100 · Efectivo']);
  });

  it('shows calendar dates without shifting the day', () => {
    expect(display('endDate', { endDate: '2030-01-01' })).toMatch(/^1 .*2030$/);
    expect(display('approvedBy', { approvedBy: null })).toBe('—');
  });
});
