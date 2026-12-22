package com.managementcustomerservice.queue.infrastructure.adapter.out.persistence;

import com.managementcustomerservice.queue.domain.model.CashRegister;
import com.managementcustomerservice.queue.domain.model.Ticket;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
interface QueueEntityMapper {
    @Mapping(target = "cashierIds", expression = "java(entity.getCashierIds())")
    CashRegister toDomain(CashRegisterEntity entity);

    Ticket toDomain(TicketEntity entity);

    void update(Ticket ticket, @MappingTarget TicketEntity entity);
}
