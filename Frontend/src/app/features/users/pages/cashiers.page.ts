import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { UsersService } from '@api/api/users.service';
import { Cashier } from '@api/model/cashier';
import { Resource } from '@shared/records/models/resource';
import { ResourceList } from '@shared/records/components/resource-list';
import { PageHeader } from '@shared/ui/page-header';

@Component({
  selector: 'app-cashiers-page',
  imports: [PageHeader, ResourceList],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<app-page-header
      heading="Cajeros"
      summary="Cajeros activos que puedes asignar a una caja."
    />
    <app-resource-list [resource]="resource" />`,
})
export class CashiersPage {
  private readonly api = inject(UsersService);
  protected readonly resource: Resource<Cashier> = {
    searchLabel: 'Buscar por usuario',
    empty: {
      title: 'No hay cajeros activos',
      hint: 'Crea un usuario con rol de cajero para que un administrador lo apruebe.',
    },
    columns: [{ header: 'Usuario', value: (cashier) => cashier.username }],
    load: ({ page, size, search }) => this.api.listCashiers(page, size, search),
  };
}
