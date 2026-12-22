package com.managementcustomerservice.customer.infrastructure.adapter.out.persistence.repository;

import com.managementcustomerservice.customer.infrastructure.adapter.out.persistence.entity.CustomerEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface CustomerJpaRepository extends JpaRepository<CustomerEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CustomerEntity c where c.id = :id and c.deletedAt is null")
    Optional<CustomerEntity> findForUpdate(UUID id);

    Optional<CustomerEntity> findByUserIdAndDeletedAtIsNull(UUID userId);

    Optional<CustomerEntity> findByIdentificationAndDeletedAtIsNull(String identification);

    @Query("""
        select c from CustomerEntity c where c.deletedAt is null
        and (c.firstName || ' ' || c.lastName) ilike :pattern escape '!'
        """)
    Page<CustomerEntity> search(String pattern, Pageable page);
}
