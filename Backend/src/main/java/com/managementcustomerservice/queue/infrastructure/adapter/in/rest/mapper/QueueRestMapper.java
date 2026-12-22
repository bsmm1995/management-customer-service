package com.managementcustomerservice.queue.infrastructure.adapter.in.rest.mapper;

import com.managementcustomerservice.generated.model.CashRegisterDto;
import com.managementcustomerservice.generated.model.TicketDto;
import com.managementcustomerservice.generated.model.TicketStatusDto;
import com.managementcustomerservice.generated.model.TicketTypeDto;
import com.managementcustomerservice.queue.application.dto.view.CashRegisterView;
import com.managementcustomerservice.queue.application.dto.view.TicketView;
import com.managementcustomerservice.queue.domain.model.TicketStatus;
import com.managementcustomerservice.queue.domain.model.TicketType;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface QueueRestMapper {
    TicketStatus toDomain(TicketStatusDto status);

    TicketType toDomain(TicketTypeDto type);

    List<TicketDto> toTicketDtos(List<TicketView> tickets);

    List<CashRegisterDto> toRegisterDtos(List<CashRegisterView> registers);
}
