import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { PaymentMethodsService } from '@api/api/paymentMethods.service';
import { PaymentMethod } from '@api/model/paymentMethod';
import { PaymentMethodRequest } from '@api/model/paymentMethodRequest';
import { SessionStore } from '@core/session/session.store';
import { nameField } from '@shared/forms/fields';
import { recordAction } from '@shared/records/models/record-action';
import { Resource } from '@shared/records/models/resource';
import { ResourceList } from '@shared/records/components/resource-list';
import { PageHeader } from '@shared/ui/page-header';

const groups = [{ fields: [nameField] }];

@Component({
  selector: 'app-payment-methods-page',
  imports: [PageHeader, ResourceList],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<app-page-header
      heading="Formas de pago"
      summary="Opciones que el cliente puede elegir al contratar."
    />
    <app-resource-list [resource]="resource" />`,
})
export class PaymentMethodsPage {
  private readonly api = inject(PaymentMethodsService);
  private readonly admin = inject(SessionStore).profile()?.role === 'ADMIN';

  protected readonly resource: Resource<PaymentMethod> = {
    searchLabel: 'Buscar por nombre',
    empty: { title: 'No hay formas de pago', hint: 'Cambia la búsqueda o crea una.' },
    columns: [{ header: 'Nombre', value: (method) => method.name }],
    load: ({ page, size, search }) => this.api.listPaymentMethods(page, size, search),
    create: this.admin
      ? recordAction<PaymentMethodRequest>({
          label: 'Crear forma de pago',
          icon: 'pi pi-plus',
          groups,
          run: (method) => this.api.createPaymentMethod(method),
        })
      : undefined,
    actions: (method) =>
      this.admin
        ? [
            recordAction<PaymentMethodRequest>({
              label: 'Editar',
              icon: 'pi pi-pencil',
              groups,
              initial: method,
              run: (changes) => this.api.updatePaymentMethod(method.id, changes),
            }),
            {
              label: 'Dar de baja',
              icon: 'pi pi-trash',
              danger: true,
              description: 'Ya no se podrá elegir. No es posible si un contrato vigente la usa.',
              run: () => this.api.deletePaymentMethod(method.id),
            },
          ]
        : [],
  };
}
