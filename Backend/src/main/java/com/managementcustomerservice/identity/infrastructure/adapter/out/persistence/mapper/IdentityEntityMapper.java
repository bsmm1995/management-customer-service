package com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.mapper;

import com.managementcustomerservice.identity.application.dto.view.CashierView;
import com.managementcustomerservice.identity.application.dto.view.UserView;
import com.managementcustomerservice.identity.domain.model.Account;
import com.managementcustomerservice.identity.domain.model.LoginAttempts;
import com.managementcustomerservice.identity.domain.model.PasswordReset;
import com.managementcustomerservice.identity.domain.model.Session;
import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.entity.PasswordResetEntity;
import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.entity.SessionEntity;
import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.entity.StaffEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface IdentityEntityMapper {
    @Mapping(target = "approvedBy", source = "approvedBy.username")
    UserView toUserView(StaffEntity entity);

    CashierView toCashierView(StaffEntity entity);

    @Mapping(target = "approverId", source = "approvedBy.id")
    @Mapping(target = "attempts", source = "entity")
    Account toDomain(StaffEntity entity);

    // LoginAttempts.fail returns its own type, so MapStruct mistakes it for a setter.
    @Mapping(target = "fail", ignore = true)
    LoginAttempts toAttempts(StaffEntity entity);

    @BeanMapping(ignoreUnmappedSourceProperties = "id")
    @Mapping(target = "failures", source = "attempts.failures")
    @Mapping(target = "lockedUntil", source = "attempts.lockedUntil")
    @Mapping(target = "approvedBy", ignore = true)
    void update(Account account, @MappingTarget StaffEntity entity);

    @Mapping(target = "accountId", source = "userId")
    PasswordReset toDomain(PasswordResetEntity entity);

    @Mapping(target = "userId", source = "accountId")
    PasswordResetEntity toEntity(PasswordReset reset);

    @Mapping(target = "accountId", source = "userId")
    Session toDomain(SessionEntity entity);

    @Mapping(target = "userId", source = "accountId")
    SessionEntity toEntity(Session session);
}
