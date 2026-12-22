import { ChangeDetectionStrategy, Component } from '@angular/core';
import { PageHeader } from '@shared/ui/page-header';
import { UserList } from '@features/users/components/user-list';

@Component({
  selector: 'app-users-page',
  imports: [PageHeader, UserList],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<app-page-header
      heading="Usuarios"
      summary="Cuentas del personal. Un administrador aprueba las que crean los gestores."
    />
    <app-user-list />`,
})
export class UsersPage {}
