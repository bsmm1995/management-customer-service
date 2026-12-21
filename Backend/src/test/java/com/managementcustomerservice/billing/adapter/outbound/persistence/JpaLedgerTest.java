package com.managementcustomerservice.billing.adapter.outbound.persistence;

import com.managementcustomerservice.billing.domain.Agreement;
import com.managementcustomerservice.billing.domain.BillingError;
import com.managementcustomerservice.billing.domain.ContractStatus;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Database;
import com.managementcustomerservice.shared.adapter.outbound.persistence.EntityStore;
import com.managementcustomerservice.shared.domain.BusinessDay;
import com.managementcustomerservice.shared.domain.CommonError;
import com.managementcustomerservice.shared.domain.Problem;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class JpaLedgerTest {
    private final EntityStore store = mock(EntityStore.class);
    private final JpaLedger ledger = new JpaLedger(store, mock(Database.class), Mappers.getMapper(BillingEntityMapper.class));
    private final LocalDate end = LocalDate.of(2099, 6, 30);
    private final ContractEntity contract = new ContractEntity();

    @BeforeEach
    void storedContract() {
        contract.setStatus(ContractStatus.ACTIVE);
        contract.setEndDate(end);
        when(store.locked(ContractEntity.class, 1)).thenReturn(contract);
    }

    @Test
    void replacedAndExpiredContractsAreNotCurrent() {
        contract.setStatus(ContractStatus.REPLACED);
        assertMissing();
        contract.setStatus(ContractStatus.RENEWED);
        contract.setEndDate(BusinessDay.today().minusDays(1));
        assertMissing();
    }

    private void assertMissing() {
        assertEquals(CommonError.RESOURCE_NOT_FOUND, assertThrows(Problem.class, () -> ledger.current(1)).error());
    }

    @Test
    void creationDistinguishesSubscriptionFromRenewal() {
        var agreement = new Agreement(2, 3, 4, end);
        ledger.create(agreement, null);
        ledger.create(agreement, 1L);
        var saved = ArgumentCaptor.forClass(ContractEntity.class);
        verify(store, times(2)).insert(saved.capture());
        assertEquals(ContractStatus.ACTIVE, saved.getAllValues().getFirst().getStatus());
        assertEquals(ContractStatus.RENEWED, saved.getAllValues().getLast().getStatus());
        assertEquals(1, saved.getAllValues().getLast().getPreviousId());
    }

    @Test
    void cancellationEndsTheContractToday() {
        ledger.cancel(1);
        assertEquals(ContractStatus.CANCELLED, contract.getStatus());
        assertEquals(BusinessDay.today(), contract.getEndDate());
    }

    @ParameterizedTest
    @EnumSource(names = {"ACTIVE", "RENEWED"})
    void currentContractsCannotBeArchived(ContractStatus status) {
        contract.setStatus(status);
        assertEquals(BillingError.ACTIVE_CONTRACT, assertThrows(Problem.class, () -> ledger.archive(1)).error());
        verify(store, never()).retire(any());
    }

    @Test
    void closedContractsCanBeArchived() {
        contract.setStatus(ContractStatus.CANCELLED);
        ledger.archive(1);
        verify(store).retire(contract);
    }
}
