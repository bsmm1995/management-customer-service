package com.managementcustomerservice.shared.domain;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Tickets, contracts and reports follow the Ecuadorian calendar day.
 */
public final class BusinessDay {
    private static final ZoneId ZONE = ZoneId.of("America/Guayaquil");

    private BusinessDay() {
    }

    public static LocalDate today() {
        return LocalDate.now(ZONE);
    }
}
