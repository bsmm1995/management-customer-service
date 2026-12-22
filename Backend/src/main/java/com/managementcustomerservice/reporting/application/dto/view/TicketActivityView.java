package com.managementcustomerservice.reporting.application.dto.view;

import java.util.UUID;

public record TicketActivityView(UUID id, String name, long attended) {
}
