import { inject, Injectable } from '@angular/core';
import { CashRegistersService } from '@api/api/cashRegisters.service';
import { ContractsService } from '@api/api/contracts.service';
import { CustomersService } from '@api/api/customers.service';
import { PaymentMethodsService } from '@api/api/paymentMethods.service';
import { ServicePlansService } from '@api/api/servicePlans.service';
import { UsersService } from '@api/api/users.service';
import { CashRegister } from '@api/model/cashRegister';
import { ContractStatus } from '@api/model/contractStatus';
import { map, of } from 'rxjs';
import { formatMoney } from '@shared/formatting/format';
import { Option } from '@shared/formatting/labels';
import { Field } from './field';

const LIMIT = 100;
const CURRENT: ContractStatus[] = ['ACTIVE', 'RENEWED'];

/** Fields whose options are records of the API. */
@Injectable({ providedIn: 'root' })
export class Lookups {
  private readonly contracts = inject(ContractsService);
  private readonly customers = inject(CustomersService);
  private readonly methods = inject(PaymentMethodsService);
  private readonly plans = inject(ServicePlansService);
  private readonly registers = inject(CashRegistersService);
  private readonly users = inject(UsersService);

  /** Cashiers of every register loaded so far, so choosing one needs no second request. */
  private readonly staff = new Map<string, Option[]>();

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
              .map((register) => this.offer(register)),
          ),
        ),
  };

  readonly registerCashier: Field = {
    ...this.cashier,
    dependsOn: 'registerId',
    lookup: (_, form) => of(this.staff.get(String(form['registerId'])) ?? []),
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
              .filter(({ status }) => CURRENT.includes(status))
              .map((contract) => ({
                value: contract.id,
                label: `N.º ${contract.number} · ${contract.serviceName} · ${formatMoney(contract.monthlyPrice)}`,
              })),
          ),
        ),
    };
  }

  private offer({ id, name, cashiers }: CashRegister): Option {
    this.staff.set(
      id,
      cashiers.map((cashier) => ({ value: cashier.id, label: cashier.username })),
    );
    return { value: id, label: name };
  }
}
