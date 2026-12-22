package com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.repository;

import com.managementcustomerservice.queue.domain.model.TicketStatus;
import com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.entity.TicketEntity;
import jakarta.persistence.LockModeType;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface TicketJpaRepository extends JpaRepository<TicketEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TicketEntity t where t.id = :id and t.deletedAt is null")
    Optional<TicketEntity> findForUpdate(UUID id);

    @Query(value = "select next_ticket(:prefix, :businessDay)", nativeQuery = true)
    @Nullable String nextCode(String prefix, LocalDate businessDay);

    Optional<TicketEntity> findByRegisterIdAndStatusAndDeletedAtIsNull(UUID registerId, TicketStatus status);

    boolean existsByCustomerIdAndStatusInAndDeletedAtIsNull(UUID customerId, Collection<TicketStatus> statuses);

    boolean existsByCashierIdAndStatusInAndDeletedAtIsNull(UUID cashierId, Collection<TicketStatus> statuses);

    boolean existsByRegisterIdAndStatusInAndDeletedAtIsNull(UUID registerId, Collection<TicketStatus> statuses);
}
