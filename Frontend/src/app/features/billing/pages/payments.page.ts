import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { PaymentsService } from '@api/api/payments.service';
import { Payment } from '@api/model/payment';
import { SessionStore } from '@core/session/session.store';
import { formatMoment, formatMoney } from '@shared/formatting/format';
import { Resource } from '@shared/records/models/resource';
import { ResourceList } from '@shared/records/components/resource-list';
import { PageHeader } from '@shared/ui/page-header';

@Component({
  selector: 'app-payments-page',
  imports: [PageHeader, ResourceList],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<app-page-header
      heading="Pagos"
      summary="Pagos registrados en caja, con la hora de Ecuador."
    />
    <app-resource-list [resource]="resource" />`,
})
export class PaymentsPage {
  private readonly api = inject(PaymentsService);
  private readonly admin = inject(SessionStore).profile()?.role === 'ADMIN';

  protected readonly resource: Resource<Payment> = {
    searchLabel: 'Número de contrato',
    empty: { title: 'No hay pagos', hint: 'Aparecerán al completar un turno de pago.' },
    columns: [
      { header: 'Pago', value: (payment) => `N.º ${payment.number}` },
      { header: 'Contrato', value: (payment) => `N.º ${payment.contractNumber}` },
      { header: 'Fecha', value: (payment) => formatMoment(payment.paidAt) },
      { header: 'Valor', value: (payment) => formatMoney(payment.amount), numeric: true },
    ],
    load: ({ page, size, search }) => this.api.listPayments(page, size, search),
    actions: ({ id }) =>
      this.admin
        ? [
            {
              label: 'Anular',
              icon: 'pi pi-ban',
              danger: true,
              description: 'El pago dejará de contar. La anulación queda registrada a tu nombre.',
              run: () => this.api.voidPayment(id),
            },
          ]
        : [],
  };
}
