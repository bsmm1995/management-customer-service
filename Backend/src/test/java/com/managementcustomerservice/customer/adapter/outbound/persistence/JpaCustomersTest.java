package com.managementcustomerservice.customer.adapter.outbound.persistence;

import com.managementcustomerservice.customer.application.CustomerDetails;
import com.managementcustomerservice.customer.domain.CustomerStatus;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Database;
import com.managementcustomerservice.shared.adapter.outbound.persistence.EntityStore;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class JpaCustomersTest {
    private static final CustomerDetails DETAILS = new CustomerDetails("Ana", "Mora", "0102030405",
        "ana@example.org", "0991234567", "Sample street and number 10", "Next to the sample park");
    private final EntityStore store = mock(EntityStore.class);
    private final JpaCustomers customers = new JpaCustomers(store, mock(Database.class),
        Mappers.getMapper(CustomerEntityMapper.class));

    @Test
    void editingKeepsAccountAndStatus() {
        var customer = new CustomerEntity();
        customer.setUserId(4L);
        customer.setStatus(CustomerStatus.INACTIVE);
        when(store.locked(CustomerEntity.class, 1)).thenReturn(customer);
        customers.update(1, DETAILS);
        assertEquals("Ana", customer.getFirstName());
        assertEquals(4L, customer.getUserId());
        assertEquals(CustomerStatus.INACTIVE, customer.getStatus());
        verify(store).save();
    }
}
