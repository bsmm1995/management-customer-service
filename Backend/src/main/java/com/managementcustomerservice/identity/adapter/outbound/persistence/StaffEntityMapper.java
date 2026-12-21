package com.managementcustomerservice.identity.adapter.outbound.persistence;

import com.managementcustomerservice.identity.application.CashierView;
import com.managementcustomerservice.identity.application.UserView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
interface StaffEntityMapper {
    @Mapping(target = "approvedBy", source = "approvedBy.username")
    UserView toUser(StaffEntity staff);

    CashierView toCashier(StaffEntity staff);
}
