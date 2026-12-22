import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { ServicePlansService } from '@api/api/servicePlans.service';
import { ServicePlan } from '@api/model/servicePlan';
import { ServicePlanRequest } from '@api/model/servicePlanRequest';
import { SessionStore } from '@core/session/session.store';
import { planGroup } from '@shared/forms/fields';
import { formatMoney, formatNumber } from '@shared/formatting/format';
import { recordAction } from '@shared/records/models/record-action';
import { Resource } from '@shared/records/models/resource';
import { ResourceList } from '@shared/records/components/resource-list';
import { PageHeader } from '@shared/ui/page-header';

@Component({
  selector: 'app-plans-page',
  imports: [PageHeader, ResourceList],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<app-page-header
      heading="Planes"
      summary="Planes de internet que se pueden contratar, con su precio mensual."
    />
    <app-resource-list [resource]="resource" />`,
})
export class PlansPage {
  private readonly api = inject(ServicePlansService);
  private readonly admin = inject(SessionStore).profile()?.role === 'ADMIN';

  protected readonly resource: Resource<ServicePlan> = {
    searchLabel: 'Buscar por nombre',
    empty: { title: 'No hay planes', hint: 'Cambia la búsqueda o crea un plan.' },
    columns: [
      { header: 'Plan', value: (plan) => plan.name },
      { header: 'Descripción', value: (plan) => plan.description },
      { header: 'Equipo', value: (plan) => plan.equipment },
      { header: 'Mbps', value: (plan) => formatNumber(plan.speedMbps), numeric: true },
      { header: 'Precio', value: (plan) => formatMoney(plan.price), numeric: true },
    ],
    load: ({ page, size, search }) => this.api.listServicePlans(page, size, search),
    create: this.admin
      ? recordAction<ServicePlanRequest>({
          label: 'Crear plan',
          icon: 'pi pi-plus',
          groups: [planGroup],
          run: (plan) => this.api.createServicePlan(plan),
        })
      : undefined,
    actions: (plan) =>
      this.admin
        ? [
            recordAction<ServicePlanRequest>({
              label: 'Editar',
              icon: 'pi pi-pencil',
              groups: [planGroup],
              initial: plan,
              run: (changes) => this.api.updateServicePlan(plan.id, changes),
            }),
            {
              label: 'Dar de baja',
              icon: 'pi pi-trash',
              danger: true,
              description: 'Ya no se podrá contratar. No es posible si un contrato vigente lo usa.',
              run: () => this.api.deleteServicePlan(plan.id),
            },
          ]
        : [],
  };
}
