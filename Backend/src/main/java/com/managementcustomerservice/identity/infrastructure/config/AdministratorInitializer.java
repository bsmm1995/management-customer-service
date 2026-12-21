package com.managementcustomerservice.identity.infrastructure.config;

import com.managementcustomerservice.identity.application.port.out.AccountRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.PasswordHasherPort;
import com.managementcustomerservice.identity.domain.model.Account;
import com.managementcustomerservice.identity.domain.model.AccountStatus;
import com.managementcustomerservice.shared.domain.model.Role;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates the first administrator of an empty installation. Later configuration changes do not affect it.
 */
@Component
@RequiredArgsConstructor
class AdministratorInitializer implements ApplicationRunner {
    private final AccountRepositoryPort accounts;
    private final PasswordHasherPort passwords;
    private final IdentityProperties properties;

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        if (accounts.administratorExists()) return;
        var administrator = properties.administrator();
        accounts.save(Account.builder().username(administrator.username()).email(administrator.email())
            .passwordHash(passwords.hash(administrator.password())).role(Role.ADMIN).status(AccountStatus.ACTIVE).build());
    }
}
