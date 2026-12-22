package com.managementcustomerservice.identity.application.port.in;

import com.managementcustomerservice.identity.application.dto.command.CreateStaffCommand;
import com.managementcustomerservice.identity.application.dto.command.UpdateStaffCommand;
import com.managementcustomerservice.identity.application.dto.view.CashierView;
import com.managementcustomerservice.identity.application.dto.view.UserView;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.util.UUID;

public interface StaffManagementUseCase {
    UUID create(CreateStaffCommand command);

    void update(UUID id, UpdateStaffCommand command);

    void approve(UUID id);

    void retire(UUID id);

    PageResult<UserView> list(PageQuery query);

    PageResult<CashierView> listCashiers(PageQuery query);
}
