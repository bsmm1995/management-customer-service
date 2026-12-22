package com.managementcustomerservice.identity.application.port.in;

import com.managementcustomerservice.identity.application.dto.view.MenuEntryView;
import com.managementcustomerservice.identity.application.dto.view.ProfileView;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

public interface ProfileUseCase {
    ProfileView current();

    PageResult<MenuEntryView> menu(PageQuery query);
}
