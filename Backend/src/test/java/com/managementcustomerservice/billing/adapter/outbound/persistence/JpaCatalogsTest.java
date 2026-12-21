package com.managementcustomerservice.billing.adapter.outbound.persistence;

import com.managementcustomerservice.billing.domain.BillingError;
import com.managementcustomerservice.shared.adapter.outbound.persistence.EntityStore;
import com.managementcustomerservice.shared.domain.Problem;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class JpaCatalogsTest {
    private final EntityStore store = mock(EntityStore.class);
    private final JpaCatalogs catalogs = new JpaCatalogs(store, Mappers.getMapper(BillingEntityMapper.class));

    @Test
    void entriesInUseAreKept() {
        when(store.locked(ServiceEntity.class, 1)).thenReturn(mock(ServiceEntity.class));
        when(store.locked(MethodEntity.class, 1)).thenReturn(mock(MethodEntity.class));
        when(store.exists(eq(ContractEntity.class), any())).thenReturn(true);
        assertEquals(BillingError.CATALOG_IN_USE, assertThrows(Problem.class, () -> catalogs.retirePlan(1)).error());
        assertEquals(BillingError.CATALOG_IN_USE, assertThrows(Problem.class, () -> catalogs.retireMethod(1)).error());
        verify(store, never()).retire(any());
    }
}
