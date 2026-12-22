package com.managementcustomerservice.identity.application.port.out;

import com.managementcustomerservice.identity.application.dto.view.MenuEntryView;
import com.managementcustomerservice.identity.application.dto.view.ProfileView;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.domain.model.Role;

public interface ProfileQueryPort {
    ProfileView findProfile(long accountId);

    PageResult<MenuEntryView> findMenu(PageQuery query, Role role);
}
