package com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.adapter;

import com.managementcustomerservice.identity.application.dto.view.CashierView;
import com.managementcustomerservice.identity.application.dto.view.UserView;
import com.managementcustomerservice.identity.application.port.out.AccountRepositoryPort;
import com.managementcustomerservice.identity.domain.model.Account;
import com.managementcustomerservice.identity.domain.model.AccountStatus;
import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.entity.StaffEntity;
import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.mapper.IdentityEntityMapper;
import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.repository.StaffJpaRepository;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.domain.model.Role;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query.Pages;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query.SearchPattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Clock;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
class AccountPersistenceAdapter implements AccountRepositoryPort {
    private static final Set<Role> STAFF = Arrays.stream(Role.values()).filter(Role::isStaff)
        .collect(Collectors.toUnmodifiableSet());
    private final StaffJpaRepository repository;
    private final IdentityEntityMapper mapper;
    private final Clock clock;

    @Override
    public Optional<Account> findForUpdate(UUID id) {
        return repository.findForUpdate(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Account> findByUsernameForUpdate(String username) {
        return repository.findByUsernameForUpdate(username).map(mapper::toDomain);
    }

    @Override
    public Optional<Account> findByEmailForUpdate(String email) {
        return repository.findByEmailForUpdate(email).map(mapper::toDomain);
    }

    @Override
    public boolean administratorExists() {
        return repository.existsByRole(Role.ADMIN);
    }

    @Override
    public UUID save(Account account) {
        var entity = account.getId() == null ? new StaffEntity() : repository.getReferenceById(account.getId());
        mapper.update(account, entity);
        entity.setApprovedBy(account.getApproverId() == null ? null : repository.getReferenceById(account.getApproverId()));
        return repository.saveAndFlush(entity).getId();
    }

    @Override
    public void retire(UUID id) {
        var entity = repository.getReferenceById(id);
        entity.retire(clock.instant());
        repository.saveAndFlush(entity);
    }

    @Override
    public PageResult<UserView> findStaff(PageQuery query) {
        return Pages.toResult(repository.findByRoles(STAFF, SearchPattern.containing(query.text()),
            Pages.newestFirst(query)), mapper::toUserView);
    }

    @Override
    public PageResult<UserView> findPendingStaff(PageQuery query, UUID creator) {
        return Pages.toResult(repository.findByCreator(STAFF, AccountStatus.PENDING, creator,
            SearchPattern.containing(query.text()), Pages.newestFirst(query)), mapper::toUserView);
    }

    @Override
    public PageResult<CashierView> findActiveCashiers(PageQuery query) {
        return Pages.toResult(repository.findByRoleAndStatus(Role.CASHIER, AccountStatus.ACTIVE,
            SearchPattern.containing(query.text()), Pages.newestFirst(query)), mapper::toCashierView);
    }
}
