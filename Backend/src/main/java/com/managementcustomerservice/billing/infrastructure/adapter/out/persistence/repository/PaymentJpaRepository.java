package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.repository;

import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity.PaymentEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PaymentJpaRepository extends JpaRepository<PaymentEntity, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PaymentEntity p where p.id = :id and p.deletedAt is null")
    Optional<PaymentEntity> findForUpdate(long id);

    Page<PaymentEntity> findByDeletedAtIsNull(Pageable page);

    Page<PaymentEntity> findByContractIdAndDeletedAtIsNull(long contractId, Pageable page);
}
