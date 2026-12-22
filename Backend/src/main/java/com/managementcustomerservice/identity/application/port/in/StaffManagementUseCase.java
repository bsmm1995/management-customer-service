package com.managementcustomerservice.identity.application.port.in;

import com.managementcustomerservice.identity.application.dto.command.CreateStaffCommand;
import com.managementcustomerservice.identity.application.dto.command.UpdateStaffCommand;
import com.managementcustomerservice.identity.application.dto.view.CashierView;
import com.managementcustomerservice.identity.application.dto.view.UserView;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

public interface StaffManagementUseCase {
    long create(CreateStaffCommand command);

    void update(long id, UpdateStaffCommand command);

    void approve(long id);

    void retire(long id);

    PageResult<UserView> list(PageQuery query);

    PageResult<CashierView> listCashiers(PageQuery query);
}
