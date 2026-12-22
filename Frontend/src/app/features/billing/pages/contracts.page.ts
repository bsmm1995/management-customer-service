import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { ContractsService } from '@api/api/contracts.service';
import { Contract } from '@api/model/contract';
import { SessionStore } from '@core/session/session.store';
import { formatDate, formatMoney } from '@shared/formatting/format';
import { contractStatuses } from '@shared/formatting/labels';
import { RecordAction } from '@shared/records/models/record-action';
import { Resource } from '@shared/records/models/resource';
import { ResourceList } from '@shared/records/components/resource-list';
import { PageHeader } from '@shared/ui/page-header';

@Component({
  selector: 'app-contracts-page',
  imports: [PageHeader, ResourceList],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<app-page-header
      heading="Contratos"
      summary="Se crean, cambian y cancelan al atender un turno, para conservar quién hizo cada cambio."
    />
    <app-resource-list [resource]="resource" />`,
})
export class ContractsPage {
  private readonly api = inject(ContractsService);
  private readonly admin = inject(SessionStore).profile()?.role === 'ADMIN';

  protected readonly resource: Resource<Contract> = {
    searchLabel: 'Número de contrato',
    empty: { title: 'No hay contratos', hint: 'Aparecerán al completar un turno de contratación.' },
    columns: [
      { header: 'Contrato', value: (contract) => `N.º ${contract.number}` },
      { header: 'Cliente', value: (contract) => contract.customerName },
      { header: 'Plan', value: (contract) => contract.serviceName },
      {
        header: 'Precio acordado',
        value: (contract) => formatMoney(contract.monthlyPrice),
        numeric: true,
      },
      { header: 'Forma de pago', value: (contract) => contract.methodName },
      { header: 'Inicio', value: (contract) => formatDate(contract.startDate) },
      { header: 'Fin', value: (contract) => formatDate(contract.endDate) },
      {
        header: 'Estado',
        value: (contract) => contractStatuses[contract.status].label,
        status: (contract) => contractStatuses[contract.status],
      },
    ],
    load: ({ page, size, search }) => this.api.listContracts(page, size, search),
    actions: (contract) => this.actionsOf(contract),
  };

  private actionsOf({ id, status }: Contract): RecordAction[] {
    if (!this.admin || !['CANCELLED', 'REPLACED'].includes(status)) return [];
    return [
      {
        label: 'Archivar',
        icon: 'pi pi-box',
        danger: true,
        description: 'El contrato cerrado saldrá de la lista. Su historial se conserva.',
        run: () => this.api.archiveContract(id),
      },
    ];
  }
}
