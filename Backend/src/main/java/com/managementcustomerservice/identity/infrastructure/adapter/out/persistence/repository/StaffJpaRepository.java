package com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.repository;

import com.managementcustomerservice.identity.domain.model.AccountStatus;
import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.entity.StaffEntity;
import com.managementcustomerservice.shared.domain.model.Role;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface StaffJpaRepository extends JpaRepository<StaffEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StaffEntity s where s.id = :id and s.deletedAt is null")
    Optional<StaffEntity> findForUpdate(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StaffEntity s where lower(s.username) = lower(:username) and s.deletedAt is null")
    Optional<StaffEntity> findByUsernameForUpdate(String username);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StaffEntity s where lower(s.email) = lower(:email) and s.deletedAt is null")
    Optional<StaffEntity> findByEmailForUpdate(String email);

    boolean existsByRole(Role role);

    @EntityGraph(attributePaths = "approvedBy")
    @Query("""
        select s from StaffEntity s where s.deletedAt is null and s.role in :roles
        and s.username ilike :pattern escape '!'
        """)
    Page<StaffEntity> findByRoles(Collection<Role> roles, String pattern, Pageable page);

    @Query("""
        select s from StaffEntity s where s.deletedAt is null and s.role in :roles and s.status = :status
        and s.createdBy = :creator and s.username ilike :pattern escape '!'
        """)
    Page<StaffEntity> findByCreator(Collection<Role> roles, AccountStatus status, UUID creator, String pattern,
                                    Pageable page);

    @Query("""
        select s from StaffEntity s where s.deletedAt is null and s.role = :role and s.status = :status
        and s.username ilike :pattern escape '!'
        """)
    Page<StaffEntity> findByRoleAndStatus(Role role, AccountStatus status, String pattern, Pageable page);
}
