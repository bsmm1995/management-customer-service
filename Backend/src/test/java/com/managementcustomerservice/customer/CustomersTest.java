package com.managementcustomerservice.customer;

import com.managementcustomerservice.identity.application.Accounts;
import com.managementcustomerservice.shared.adapter.Actor;
import com.managementcustomerservice.shared.adapter.Database;
import com.managementcustomerservice.shared.domain.Problem;
import contract.model.CustomerInput;
import com.managementcustomerservice.shared.application.Search;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceException;
import java.sql.SQLException;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CustomersTest {
    private final EntityManager em = mock(EntityManager.class);
    private final Actor actor = mock(Actor.class);
    private final Database db = mock(Database.class);
    private final Customers customers = new Customers(em, actor, mock(Accounts.class), db,
            mock(com.managementcustomerservice.queue.application.CounterPort.class));

    @Test
    void retirementLocksAndSoftDeletesActiveCustomer() {
        var customer = new CustomerEntity();
        when(em.find(CustomerEntity.class, 1L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(customer);
        customers.delete(1);
        assertNotNull(customer.deletedAt);
        verify(actor).require("CASHIER");
        verify(em).flush();
    }

    @Test
    void retirementRejectsOpenContracts() {
        var customer = new CustomerEntity();
        when(em.find(CustomerEntity.class, 1L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(customer);
        when(db.exists(anyString(), eq(1L))).thenReturn(true);
        var error = assertThrows(Problem.class, () -> customers.delete(1));
        assertEquals(409, error.status());
        assertNull(customer.deletedAt);
        verify(em, never()).flush();
    }

    @Test
    void retirementRejectsUnfinishedTickets() {
        var customer = new CustomerEntity();
        when(em.find(CustomerEntity.class, 1L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(customer);
        when(db.exists(contains("from tickets"), eq(1L))).thenReturn(true);
        assertEquals(409, assertThrows(Problem.class, () -> customers.delete(1)).status());
        assertNull(customer.deletedAt);
        verify(em, never()).flush();
    }

    @Test
    void retirementRejectsMissingAndRetiredCustomers() {
        assertEquals(404, assertThrows(Problem.class, () -> customers.delete(1)).status());
        var customer = new CustomerEntity();
        customer.deletedAt = Instant.now();
        when(em.find(CustomerEntity.class, 2L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(customer);
        assertEquals(404, assertThrows(Problem.class, () -> customers.delete(2)).status());
        verifyNoInteractions(db);
    }

    @Test
    void deniedActorCannotAccessDatabase() {
        doThrow(new Problem(403, "ACCESS_DENIED")).when(actor).require("CASHIER");
        assertEquals(403, assertThrows(Problem.class, () -> customers.delete(1)).status());
        verifyNoInteractions(em, db);
    }

    @Test
    void duplicateIdentificationReturnsConflict() {
        doThrow(new PersistenceException(new SQLException("duplicate", "23505")))
                .when(em).persist(any(CustomerEntity.class));
        var error = assertThrows(Problem.class, () -> customers.create(new CustomerInput()));
        assertEquals(409, error.status());
        verify(actor).require("CASHIER");
    }

    @Test
    void searchEscapesWildcardCharacters() {
        assertEquals("%a!%!_!!b%", new Search(0, 10, " a%_!b  ").pattern());
        assertEquals("%%", new Search(0, 10, null).pattern());
    }
}
