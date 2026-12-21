import { inject, Injectable } from '@angular/core';
import { map, Observable, of } from 'rxjs';
import { BillingService } from '../../api/api/billing.service';
import { CustomersService } from '../../api/api/customers.service';
import { IdentityService } from '../../api/api/identity.service';
import { QueueService } from '../../api/api/queue.service';
import { Cashier } from '../../api/model/cashier';
import { display } from './columns';
import { Row } from './fields';

export interface Choice {
  value: number;
  label: string;
}

const LIMIT = 100;
const cashierChoice = (cashier: Cashier): Choice => ({
  value: cashier.id,
  label: cashier.username,
});

/** Finds the records offered by the selectors, so nobody types an identifier. */
@Injectable({ providedIn: 'root' })
export class Lookups {
  private readonly billing = inject(BillingService);
  private readonly customers = inject(CustomersService);
  private readonly identity = inject(IdentityService);
  private readonly queue = inject(QueueService);

  find(field: string, term: string, row: Row, form: Row): Observable<Choice[]> {
    const search = term || undefined;
    switch (field) {
      case 'serviceId':
        return this.billing.services(0, LIMIT, search).pipe(
          map(({ data }) =>
            data.map((plan) => ({
              value: plan.id,
              label: `${plan.name} · ${plan.speedMbps} Mbps · ${display('price', { ...plan })}`,
            })),
          ),
        );
      case 'methodId':
        return this.billing
          .methods(0, LIMIT, search)
          .pipe(
            map(({ data }) => data.map((method) => ({ value: method.id, label: method.name }))),
          );
      case 'contractId':
        return this.billing.contracts(0, LIMIT, undefined, Number(row['customerId'])).pipe(
          map(({ data }) =>
            data
              .filter((contract) => ['ACTIVE', 'RENEWED'].includes(contract.status))
              .map((contract) => ({
                value: contract.id,
                label: `N.º ${contract.id} · ${contract.serviceName} · ${contract.methodName}`,
              })),
          ),
        );
      case 'customerId':
        return this.customers.customers(0, LIMIT, search).pipe(
          map(({ data }) =>
            data
              .filter((customer) => customer.status === 'ACTIVE')
              .map(({ id, firstName, lastName, identification }) => ({
                value: id,
                label: `${firstName} ${lastName} · ${identification}`,
              })),
          ),
        );
      case 'registerId':
        return this.queue
          .registers(0, LIMIT, search)
          .pipe(
            map(({ data }) =>
              data
                .filter((register) => register.cashiers.length)
                .map((register) => ({ value: register.id, label: register.name })),
            ),
          );
      case 'cashierId':
        return this.cashiers(search, form);
      default:
        return of([]);
    }
  }

  private cashiers(search: string | undefined, form: Row): Observable<Choice[]> {
    if (!('registerId' in form))
      return this.identity
        .cashiers(0, LIMIT, search)
        .pipe(map(({ data }) => data.map(cashierChoice)));
    if (!form['registerId']) return of([]);
    return this.queue
      .registers(0, LIMIT)
      .pipe(
        map(
          ({ data }) =>
            data
              .find((register) => register.id === form['registerId'])
              ?.cashiers.map(cashierChoice) ?? [],
        ),
      );
  }
}
