package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.repository;

import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity.ServicePlanEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface ServicePlanJpaRepository extends JpaRepository<ServicePlanEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from ServicePlanEntity p where p.id = :id and p.deletedAt is null")
    Optional<ServicePlanEntity> findForUpdate(UUID id);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select p from ServicePlanEntity p where p.id = :id and p.deletedAt is null")
    Optional<ServicePlanEntity> findForReference(UUID id);

    @Query("select p from ServicePlanEntity p where p.deletedAt is null and p.name ilike :pattern escape '!'")
    Page<ServicePlanEntity> search(String pattern, Pageable page);
}
