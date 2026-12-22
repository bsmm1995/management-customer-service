import { ChangeDetectionStrategy, Component, inject, output } from '@angular/core';
import { UsersService } from '@api/api/users.service';
import { CreateUserRequest } from '@api/model/createUserRequest';
import { UpdateUserRequest } from '@api/model/updateUserRequest';
import { User } from '@api/model/user';
import { SessionStore } from '@core/session/session.store';
import { Field } from '@shared/forms/field';
import { emailField, newPasswordField, usernameField } from '@shared/forms/fields';
import { EMPTY, formatMoment } from '@shared/formatting/format';
import { accountStatuses, roleLabels } from '@shared/formatting/labels';
import { RecordAction, recordAction } from '@shared/records/models/record-action';
import { Resource } from '@shared/records/models/resource';
import { ResourceList } from '@shared/records/components/resource-list';

const role: Field = {
  key: 'role',
  label: 'Rol',
  kind: 'choice',
  options: [
    { value: 'MANAGER', label: roleLabels.MANAGER },
    { value: 'CASHIER', label: roleLabels.CASHIER },
  ],
};

const status: Field = {
  key: 'status',
  label: 'Estado',
  kind: 'choice',
  options: [
    { value: 'ACTIVE', label: accountStatuses.ACTIVE.label },
    { value: 'BLOCKED', label: accountStatuses.BLOCKED.label },
  ],
};

@Component({
  selector: 'app-user-list',
  imports: [ResourceList],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<app-resource-list [resource]="resource" (changed)="changed.emit()" />`,
})
export class UserList {
  readonly changed = output<void>();
  private readonly api = inject(UsersService);
  private readonly admin = inject(SessionStore).profile()?.role === 'ADMIN';

  protected readonly resource: Resource<User> = {
    searchLabel: 'Buscar por usuario',
    empty: {
      title: 'No hay usuarios',
      hint: 'Crea el primero o cambia la búsqueda.',
    },
    columns: [
      { header: 'Usuario', value: (user) => user.username },
      { header: 'Correo', value: (user) => user.email },
      { header: 'Rol', value: (user) => roleLabels[user.role] },
      {
        header: 'Estado',
        value: (user) => accountStatuses[user.status].label,
        status: (user) => accountStatuses[user.status],
      },
      { header: 'Aprobado por', value: (user) => user.approvedBy ?? EMPTY },
      { header: 'Aprobación', value: (user) => formatMoment(user.approvedAt) },
    ],
    load: ({ page, size, search }) => this.api.listUsers(page, size, search),
    importable: this.admin,
    create: recordAction<CreateUserRequest>({
      label: 'Crear usuario',
      icon: 'pi pi-user-plus',
      groups: [{ fields: [usernameField, emailField, role, newPasswordField] }],
      run: (user) => this.api.createUser(user),
    }),
    actions: (user) => (this.admin ? this.actionsOf(user) : []),
  };

  private actionsOf(user: User): RecordAction[] {
    if (user.status === 'PENDING')
      return [
        {
          label: 'Aprobar',
          icon: 'pi pi-check',
          description: 'La persona podrá iniciar sesión desde este momento.',
          run: () => this.api.approveUser(user.id),
        },
      ];
    return [
      recordAction<UpdateUserRequest>({
        label: 'Editar',
        icon: 'pi pi-pencil',
        groups: [{ fields: [usernameField, emailField, role, status] }],
        initial: user as Partial<UpdateUserRequest>,
        run: (changes) => this.api.updateUser(user.id, changes),
      }),
      {
        label: 'Dar de baja',
        icon: 'pi pi-trash',
        danger: true,
        description: 'La cuenta dejará de tener acceso. Su historial se conserva.',
        run: () => this.api.deleteUser(user.id),
      },
    ];
  }
}
