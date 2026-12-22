import { inject, Injectable } from '@angular/core';
import { CashRegistersService } from '@api/api/cashRegisters.service';
import { ContractsService } from '@api/api/contracts.service';
import { CustomersService } from '@api/api/customers.service';
import { PaymentMethodsService } from '@api/api/paymentMethods.service';
import { ServicePlansService } from '@api/api/servicePlans.service';
import { UsersService } from '@api/api/users.service';
import { map, Observable, of } from 'rxjs';
import { formatMoney } from '@shared/formatting/format';
import { contractStatuses, Option } from '@shared/formatting/labels';
import { Field, FormValue } from './field';

const LIMIT = 100;

/** Fields whose options are records of the API. */
@Injectable({ providedIn: 'root' })
export class Lookups {
  private readonly contracts = inject(ContractsService);
  private readonly customers = inject(CustomersService);
  private readonly methods = inject(PaymentMethodsService);
  private readonly plans = inject(ServicePlansService);
  private readonly registers = inject(CashRegistersService);
  private readonly users = inject(UsersService);

  readonly plan: Field = {
    key: 'serviceId',
    label: 'Plan',
    kind: 'lookup',
    lookup: (term) =>
      this.plans.listServicePlans(0, LIMIT, term || undefined).pipe(
        map(({ data }) =>
          data.map((plan) => ({
            value: plan.id,
            label: `${plan.name} · ${plan.speedMbps} Mbps · ${formatMoney(plan.price)}`,
          })),
        ),
      ),
  };

  readonly paymentMethod: Field = {
    key: 'methodId',
    label: 'Forma de pago',
    kind: 'lookup',
    lookup: (term) =>
      this.methods
        .listPaymentMethods(0, LIMIT, term || undefined)
        .pipe(map(({ data }) => data.map(({ id, name }) => ({ value: id, label: name })))),
  };

  readonly customer: Field = {
    key: 'customerId',
    label: 'Cliente',
    kind: 'lookup',
    lookup: (term) =>
      this.customers.listCustomers(0, LIMIT, term || undefined).pipe(
        map(({ data }) =>
          data
            .filter((customer) => customer.status === 'ACTIVE')
            .map((customer) => ({
              value: customer.id,
              label: `${customer.firstName} ${customer.lastName} · ${customer.identification}`,
            })),
        ),
      ),
  };

  readonly cashier: Field = {
    key: 'cashierId',
    label: 'Cajero',
    kind: 'lookup',
    lookup: (term) =>
      this.users
        .listCashiers(0, LIMIT, term || undefined)
        .pipe(map(({ data }) => data.map(({ id, username }) => ({ value: id, label: username })))),
  };

  readonly staffedRegister: Field = {
    key: 'registerId',
    label: 'Caja',
    kind: 'lookup',
    hint: 'Solo aparecen cajas con cajeros asignados.',
    lookup: (term) =>
      this.registers
        .listCashRegisters(0, LIMIT, term || undefined)
        .pipe(
          map(({ data }) =>
            data
              .filter((register) => register.cashiers.length)
              .map(({ id, name }) => ({ value: id, label: name })),
          ),
        ),
  };

  readonly registerCashier: Field = {
    ...this.cashier,
    dependsOn: 'registerId',
    lookup: (_, form) => this.cashiersOf(form),
  };

  /** Current contracts of the customer being served. */
  contractOf(customerId: string): Field {
    return {
      key: 'contractId',
      label: 'Contrato',
      kind: 'lookup',
      lookup: () =>
        this.contracts.listContracts(0, LIMIT, undefined, customerId).pipe(
          map(({ data }) =>
            data
              .filter(({ status }) => contractStatuses[status].severity === 'success')
              .map((contract) => ({
                value: contract.id,
                label: `N.º ${contract.number} · ${contract.serviceName} · ${contract.methodName}`,
              })),
          ),
        ),
    };
  }

  private cashiersOf(form: FormValue): Observable<Option[]> {
    const registerId = form['registerId'];
    if (!registerId) return of([]);
    return this.registers.listCashRegisters(0, LIMIT).pipe(
      map(({ data }) =>
        (data.find((register) => register.id === registerId)?.cashiers ?? []).map((cashier) => ({
          value: cashier.id,
          label: cashier.username,
        })),
      ),
    );
  }
}
