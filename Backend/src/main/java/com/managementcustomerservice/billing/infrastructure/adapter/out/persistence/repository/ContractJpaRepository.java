package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.repository;

import com.managementcustomerservice.billing.domain.model.ContractStatus;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity.ContractEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface ContractJpaRepository extends JpaRepository<ContractEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ContractEntity c where c.id = :id and c.deletedAt is null")
    Optional<ContractEntity> findForUpdate(UUID id);

    boolean existsByCustomerIdAndStatusInAndEndDateGreaterThanEqualAndDeletedAtIsNull(
        UUID customerId, Collection<ContractStatus> statuses, LocalDate today);

    boolean existsByServiceIdAndStatusInAndEndDateGreaterThanEqualAndDeletedAtIsNull(
        UUID serviceId, Collection<ContractStatus> statuses, LocalDate today);

    boolean existsByMethodIdAndStatusInAndEndDateGreaterThanEqualAndDeletedAtIsNull(
        UUID methodId, Collection<ContractStatus> statuses, LocalDate today);
}
