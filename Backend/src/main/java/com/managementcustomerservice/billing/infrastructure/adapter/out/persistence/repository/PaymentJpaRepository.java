package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.repository;

import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity.PaymentEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface PaymentJpaRepository extends JpaRepository<PaymentEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PaymentEntity p where p.id = :id and p.deletedAt is null")
    Optional<PaymentEntity> findForUpdate(UUID id);

    @EntityGraph(attributePaths = "contract")
    Page<PaymentEntity> findByDeletedAtIsNull(Pageable page);

    @EntityGraph(attributePaths = "contract")
    Page<PaymentEntity> findByContractNumberAndDeletedAtIsNull(long number, Pageable page);
}
