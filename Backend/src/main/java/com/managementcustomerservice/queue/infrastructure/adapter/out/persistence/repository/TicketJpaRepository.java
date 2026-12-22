package com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.repository;

import com.managementcustomerservice.queue.domain.model.TicketStatus;
import com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.entity.TicketEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

public interface TicketJpaRepository extends JpaRepository<TicketEntity, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TicketEntity t where t.id = :id and t.deletedAt is null")
    Optional<TicketEntity> findForUpdate(long id);

    @Query(value = "select next_ticket(:prefix, :businessDay)", nativeQuery = true)
    String nextCode(String prefix, LocalDate businessDay);

    Optional<TicketEntity> findByRegisterIdAndStatusAndDeletedAtIsNull(long registerId, TicketStatus status);

    boolean existsByCustomerIdAndStatusInAndDeletedAtIsNull(long customerId, Collection<TicketStatus> statuses);

    boolean existsByCashierIdAndStatusInAndDeletedAtIsNull(long cashierId, Collection<TicketStatus> statuses);

    boolean existsByRegisterIdAndStatusInAndDeletedAtIsNull(long registerId, Collection<TicketStatus> statuses);
}
