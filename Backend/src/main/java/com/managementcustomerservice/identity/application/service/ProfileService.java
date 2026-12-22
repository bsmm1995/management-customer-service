package com.managementcustomerservice.identity.application.service;

import com.managementcustomerservice.identity.application.dto.view.MenuEntryView;
import com.managementcustomerservice.identity.application.dto.view.ProfileView;
import com.managementcustomerservice.identity.application.port.in.ProfileUseCase;
import com.managementcustomerservice.identity.application.port.out.ProfileQueryPort;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
class ProfileService implements ProfileUseCase {
    private final ProfileQueryPort profiles;
    private final CurrentUserPort currentUser;

    @Override
    public ProfileView current() {
        return profiles.findProfile(currentUser.id());
    }

    @Override
    public PageResult<MenuEntryView> menu(PageQuery query) {
        return profiles.findMenu(query, currentUser.role());
    }
}
