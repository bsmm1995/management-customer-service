import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { CashRegistersService } from '@api/api/cashRegisters.service';
import { CashierAssignmentRequest } from '@api/model/cashierAssignmentRequest';
import { CashRegister } from '@api/model/cashRegister';
import { CashRegisterRequest } from '@api/model/cashRegisterRequest';
import { SessionStore } from '@core/session/session.store';
import { nameField } from '@shared/forms/fields';
import { Lookups } from '@shared/forms/lookups';
import { registerOccupancies } from '@shared/formatting/labels';
import { RecordAction, recordAction } from '@shared/records/models/record-action';
import { Resource } from '@shared/records/models/resource';
import { ResourceList } from '@shared/records/components/resource-list';
import { PageHeader } from '@shared/ui/page-header';

const MAX_CASHIERS = 2;

@Component({
  selector: 'app-registers-page',
  imports: [PageHeader, ResourceList],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<app-page-header
      heading="Cajas"
      summary="Cada caja admite dos cajeros asignados y una sola sesión abierta."
    />
    <app-resource-list [resource]="resource" />`,
})
export class RegistersPage {
  private readonly api = inject(CashRegistersService);
  private readonly lookups = inject(Lookups);
  private readonly profile = inject(SessionStore).profile();

  protected readonly resource: Resource<CashRegister> = {
    searchLabel: 'Buscar por nombre',
    empty: { title: 'No hay cajas', hint: 'Cambia la búsqueda o pide que se cree una.' },
    columns: [
      { header: 'Caja', value: (register) => register.name },
      {
        header: 'Cajeros',
        value: ({ cashiers }) =>
          cashiers.map((cashier) => cashier.username).join(', ') || 'Sin asignar',
      },
      {
        header: 'Sesión',
        value: (register) => registerOccupancies[register.session].label,
        status: (register) => registerOccupancies[register.session],
      },
    ],
    load: ({ page, size, search }) => this.api.listCashRegisters(page, size, search),
    create:
      this.profile?.role === 'ADMIN'
        ? recordAction<CashRegisterRequest>({
            label: 'Crear caja',
            icon: 'pi pi-plus',
            groups: [{ fields: [nameField] }],
            run: (register) => this.api.createCashRegister(register),
          })
        : undefined,
    actions: (register) => this.actionsOf(register),
  };

  private actionsOf(register: CashRegister): RecordAction[] {
    switch (this.profile?.role) {
      case 'ADMIN':
        return this.maintenance(register);
      case 'MANAGER':
        return this.staffing(register);
      case 'CASHIER':
        return this.session(register);
      default:
        return [];
    }
  }

  private maintenance(register: CashRegister): RecordAction[] {
    return [
      recordAction<CashRegisterRequest>({
        label: 'Editar',
        icon: 'pi pi-pencil',
        groups: [{ fields: [nameField] }],
        initial: register,
        run: (changes) => this.api.updateCashRegister(register.id, changes),
      }),
      {
        label: 'Dar de baja',
        icon: 'pi pi-trash',
        danger: true,
        description: 'La caja dejará de recibir turnos. Su historial se conserva.',
        run: () => this.api.deleteCashRegister(register.id),
      },
    ];
  }

  private staffing({ id, cashiers }: CashRegister): RecordAction[] {
    const removals = cashiers.map<RecordAction>((cashier) => ({
      label: `Retirar a ${cashier.username}`,
      icon: 'pi pi-user-minus',
      danger: true,
      description: 'El cajero no podrá abrir esta caja hasta una nueva asignación.',
      run: () => this.api.unassignCashier(id, cashier.id),
    }));
    if (cashiers.length >= MAX_CASHIERS) return removals;
    return [
      recordAction<CashierAssignmentRequest>({
        label: 'Asignar cajero',
        icon: 'pi pi-user-plus',
        groups: [{ fields: [this.lookups.cashier] }],
        run: (assignment) => this.api.assignCashier(id, assignment),
      }),
      ...removals,
    ];
  }

  private session({ id, cashiers, session }: CashRegister): RecordAction[] {
    if (!cashiers.some((cashier) => cashier.id === this.profile?.id)) return [];
    const open = { icon: 'pi pi-lock-open', run: () => this.api.openCashRegister(id) };
    switch (session) {
      case 'AVAILABLE':
        return [
          { ...open, label: 'Abrir caja', description: 'Podrás atender los turnos de esta caja.' },
        ];
      case 'PREVIOUS':
        return [
          {
            ...open,
            label: 'Retomar caja',
            description: 'La caja quedó abierta en una sesión anterior y pasará a esta.',
          },
        ];
      case 'CURRENT':
        return [
          {
            label: 'Cerrar caja',
            icon: 'pi pi-lock',
            description: 'Otro cajero asignado podrá abrirla.',
            run: () => this.api.closeCashRegister(id),
          },
        ];
      default:
        return [];
    }
  }
}
