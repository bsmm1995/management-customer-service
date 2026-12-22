import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { CustomersService } from '@api/api/customers.service';
import { Customer } from '@api/model/customer';
import { CustomerRequest } from '@api/model/customerRequest';
import { catchError, map, Observable, of, throwError } from 'rxjs';
import { ApiFailure } from '@core/http/api-failure';
import { contactGroup, personGroup } from '@shared/forms/fields';
import { maskIdentifier } from '@shared/formatting/format';
import { customerStatuses } from '@shared/formatting/labels';
import { editing, RecordAction, recordAction, removal } from '@shared/records/models/record-action';
import { PageRequest, Resource, ResourcePage } from '@shared/records/models/resource';
import { ResourceList } from '@shared/records/components/resource-list';
import { PageHeader } from '@shared/ui/page-header';

const IDENTIFICATION = /^\d{10,13}$/;
const groups = [personGroup, contactGroup];

const pageOf = (data: Customer[], timestamp: string): ResourcePage<Customer> => ({
  data,
  meta: { timestamp, pagination: { totalElements: data.length } },
});

@Component({
  selector: 'app-customers-page',
  imports: [PageHeader, ResourceList],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<app-page-header
      heading="Clientes"
      summary="Busca por nombre o escribe la identificación completa para una coincidencia exacta."
    />
    <app-resource-list [resource]="resource" />`,
})
export class CustomersPage {
  private readonly api = inject(CustomersService);

  protected readonly resource: Resource<Customer> = {
    searchLabel: 'Nombre o identificación',
    empty: { title: 'No hay clientes', hint: 'Registra uno nuevo o cambia la búsqueda.' },
    importable: true,
    columns: [
      { header: 'Cliente', value: (customer) => `${customer.firstName} ${customer.lastName}` },
      { header: 'Identificación', value: (customer) => maskIdentifier(customer.identification) },
      { header: 'Correo', value: (customer) => customer.email },
      { header: 'Teléfono', value: (customer) => customer.phone },
      {
        header: 'Estado',
        value: (customer) => customerStatuses[customer.status].label,
        status: (customer) => customerStatuses[customer.status],
      },
    ],
    load: (request) => this.load(request),
    create: recordAction<CustomerRequest>({
      label: 'Registrar cliente',
      icon: 'pi pi-user-plus',
      groups,
      run: (customer) => this.api.createCustomer(customer),
    }),
    actions: (customer) => this.actionsOf(customer),
  };

  /** Identifications travel in the body of a lookup, never in the address of a request. */
  private load({ page, size, search }: PageRequest): Observable<ResourcePage<Customer>> {
    if (!search || !IDENTIFICATION.test(search)) return this.api.listCustomers(page, size, search);
    return this.api.findCustomerByIdentification({ identification: search }).pipe(
      map(({ data, meta }) => pageOf([data], meta.timestamp)),
      catchError((failure: ApiFailure) =>
        failure.status === 404
          ? of(pageOf([], new Date().toISOString()))
          : throwError(() => failure),
      ),
    );
  }

  private actionsOf(customer: Customer): RecordAction[] {
    const active = customer.status === 'ACTIVE';
    return [
      recordAction<CustomerRequest>({
        ...editing,
        groups,
        initial: customer,
        run: (changes) => this.api.updateCustomer(customer.id, changes),
      }),
      {
        label: active ? 'Suspender' : 'Reactivar',
        icon: active ? 'pi pi-pause' : 'pi pi-play',
        description: active
          ? 'No podrá pedir turnos hasta que lo reactives.'
          : 'Podrá pedir turnos nuevamente.',
        run: () =>
          this.api.changeCustomerStatus(customer.id, { status: active ? 'INACTIVE' : 'ACTIVE' }),
      },
      {
        ...removal,
        description: 'Solo es posible sin turnos abiertos ni contratos vigentes.',
        run: () => this.api.deleteCustomer(customer.id),
      },
    ];
  }
}
