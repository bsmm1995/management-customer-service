package com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.mapper;

import com.managementcustomerservice.queue.domain.model.CashRegister;
import com.managementcustomerservice.queue.domain.model.Ticket;
import com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.entity.CashRegisterEntity;
import com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.entity.TicketEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface QueueEntityMapper {
    @Mapping(target = "cashierIds", expression = "java(entity.getCashierIds())")
    CashRegister toDomain(CashRegisterEntity entity);

    Ticket toDomain(TicketEntity entity);

    void update(Ticket ticket, @MappingTarget TicketEntity entity);
}
