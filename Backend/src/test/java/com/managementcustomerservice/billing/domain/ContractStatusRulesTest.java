package com.managementcustomerservice.billing.domain;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


class ContractStatusRulesTest {
    @Test
    void onlyActiveAndRenewedContractsAreCurrent() {
        assertEquals(java.util.List.of(ContractStatus.ACTIVE, ContractStatus.RENEWED),
            Stream.of(ContractStatus.values()).filter(ContractStatus::isCurrent).toList());
    }
}
