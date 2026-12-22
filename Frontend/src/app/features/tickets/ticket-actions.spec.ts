import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideApi } from '@core/http/provide-api';
import { Ticket } from '@api/model/ticket';
import { formatMoney } from '@shared/formatting/format';
import { Option } from '@shared/formatting/labels';
import { fieldsOf } from '@shared/records/models/record-action';
import { TicketActions } from './ticket-actions';

const ticket: Ticket = {
  id: 'ticket-9',
  customerId: 'customer-5',
  customerName: 'María Díaz',
  code: 'PS0001',
  type: 'PAYMENT',
  status: 'IN_PROGRESS',
};

describe('ticket actions', () => {
  let actions: TicketActions;
  let http: HttpTestingController;
  const labels = (...args: Parameters<TicketActions['actionsFor']>) =>
    actions.actionsFor(...args).map((action) => action.label);

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideApi()],
    });
    actions = TestBed.inject(TicketActions);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('offers each role only its part of the service', () => {
    const waiting: Ticket = { ...ticket, status: 'WAITING' };
    expect(labels('MANAGER', waiting)).toEqual(['Asignar', 'Cancelar turno']);
    expect(labels('CASHIER', waiting)).toEqual(['Atender']);
    expect(labels('CASHIER', ticket)).toEqual(['Registrar pago']);
    expect(labels('CASHIER', { ...ticket, status: 'COMPLETED' })).toEqual([]);
    expect(labels('CUSTOMER', waiting)).toEqual([]);
    expect(actions.creationFor('MANAGER')).toBeUndefined();
  });

  it('reviews the payment and sends it with the ticket being served', () => {
    const [payment] = actions.actionsFor('CASHIER', ticket);
    expect(payment.review).toBe(true);
    payment.run({ contractId: 'contract-2', amount: 19.99 }).subscribe();
    const request = http.expectOne('/api/v1/payments');
    expect(request.request.body).toEqual({
      ticketId: 'ticket-9',
      contractId: 'contract-2',
      amount: 19.99,
    });
    request.flush({ data: { id: 'payment-1' } });
  });

  it('offers only current contracts of the customer being served', () => {
    let found: Option[] = [];
    const [contract] = fieldsOf(actions.actionsFor('CASHIER', ticket)[0]);
    contract.lookup!('', {}).subscribe((options) => (found = options));
    const request = http.expectOne((r) => r.url === '/api/v1/contracts');
    expect(request.request.params.get('customerId')).toBe('customer-5');
    const terms = { serviceName: 'Fibra 100', monthlyPrice: 19.99 };
    request.flush({
      data: [
        { ...terms, id: 'contract-2', number: 2, status: 'RENEWED' },
        { ...terms, id: 'contract-1', number: 1, status: 'REPLACED' },
      ],
    });
    expect(found).toEqual([
      { value: 'contract-2', label: `N.º 2 · Fibra 100 · ${formatMoney(19.99)}` },
    ]);
  });

  it('offers the cashiers of a register found by any search', () => {
    let cashiers: Option[] = [];
    const [assign] = actions.actionsFor('MANAGER', { ...ticket, status: 'WAITING' });
    const [register, cashier] = fieldsOf(assign);
    register.lookup!('Z9', {}).subscribe();
    http
      .expectOne((r) => r.url === '/api/v1/registers' && r.params.get('search') === 'Z9')
      .flush({
        data: [{ id: 'register-150', name: 'Z9', cashiers: [{ id: 'c-1', username: 'caja2026' }] }],
      });
    cashier.lookup!('', { registerId: 'register-150' }).subscribe((found) => (cashiers = found));
    expect(cashiers).toEqual([{ value: 'c-1', label: 'caja2026' }]);
  });
});
