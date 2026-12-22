package com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.adapter;

import com.managementcustomerservice.queue.application.port.out.TicketRepositoryPort;
import com.managementcustomerservice.queue.domain.model.Ticket;
import com.managementcustomerservice.queue.domain.model.TicketStatus;
import com.managementcustomerservice.queue.domain.model.TicketType;
import com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.entity.TicketEntity;
import com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.mapper.QueueEntityMapper;
import com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.repository.TicketJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class TicketPersistenceAdapter implements TicketRepositoryPort {
    private static final Set<TicketStatus> OPEN = EnumSet.of(TicketStatus.WAITING, TicketStatus.IN_PROGRESS);
    private final TicketJpaRepository repository;
    private final QueueEntityMapper mapper;
    private final Clock clock;

    @Override
    public Optional<Ticket> findForUpdate(UUID id) {
        return repository.findForUpdate(id).map(mapper::toDomain);
    }

    @Override
    public Optional<String> nextCode(TicketType type, LocalDate businessDay) {
        return Optional.ofNullable(repository.nextCode(type.getPrefix(), businessDay));
    }

    @Override
    public UUID save(Ticket ticket) {
        var entity = ticket.getId() == null ? new TicketEntity() : repository.getReferenceById(ticket.getId());
        mapper.update(ticket, entity);
        return repository.saveAndFlush(entity).getId();
    }

    @Override
    public void retire(UUID id) {
        var entity = repository.getReferenceById(id);
        entity.retire(clock.instant());
        repository.saveAndFlush(entity);
    }

    @Override
    public Optional<UUID> findServingCashier(UUID registerId) {
        return repository.findByRegisterIdAndStatusAndDeletedAtIsNull(registerId, TicketStatus.IN_PROGRESS)
            .map(TicketEntity::getCashierId);
    }

    @Override
    public boolean hasOpenTicketsForCustomer(UUID customerId) {
        return repository.existsByCustomerIdAndStatusInAndDeletedAtIsNull(customerId, OPEN);
    }

    @Override
    public boolean hasOpenTicketsForCashier(UUID cashierId) {
        return repository.existsByCashierIdAndStatusInAndDeletedAtIsNull(cashierId, OPEN);
    }

    @Override
    public boolean hasOpenTicketsForRegister(UUID registerId) {
        return repository.existsByRegisterIdAndStatusInAndDeletedAtIsNull(registerId, OPEN);
    }
}
