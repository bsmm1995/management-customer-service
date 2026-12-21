package com.managementcustomerservice.customer.application;

import com.managementcustomerservice.billing.domain.BillingError;
import com.managementcustomerservice.customer.application.port.CustomerRepository;
import com.managementcustomerservice.customer.application.port.CustomerRepository.LockedCustomer;
import com.managementcustomerservice.customer.domain.CustomerStatus;
import com.managementcustomerservice.identity.application.Accounts;
import com.managementcustomerservice.queue.application.port.Counters;
import com.managementcustomerservice.queue.domain.QueueError;
import com.managementcustomerservice.queue.domain.TicketType;
import com.managementcustomerservice.shared.application.port.CurrentActor;
import com.managementcustomerservice.shared.domain.CommonError;
import com.managementcustomerservice.shared.domain.Problem;
import com.managementcustomerservice.shared.domain.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomersTest {
    private static final CustomerDetails DETAILS = new CustomerDetails("Ana", "Mora", "0102030405",
        "ana@example.org", "0991234567", "Sample street and number 10", "Next to the sample park");
    private final CustomerRepository repository = mock(CustomerRepository.class);
    private final CurrentActor actor = mock(CurrentActor.class);
    private final Accounts accounts = mock(Accounts.class);
    private final Counters counters = mock(Counters.class);
    private final Customers customers = new Customers(repository, actor, accounts, counters);

    @Test
    void registrationCreatesAccountCustomerAndSubscriptionTicket() {
        when(accounts.registerCustomer("customer1", "ana@example.org", "Sample123")).thenReturn(4L);
        when(repository.insert(DETAILS, 4L)).thenReturn(9L);
        assertEquals(9, customers.register(new CustomerRegistration(DETAILS, "customer1", "Sample123")));
        verify(counters).issue(9, TicketType.SUBSCRIPTION);
    }

    @Test
    void retirementAlsoRetiresTheLinkedAccount() {
        when(repository.lock(1)).thenReturn(new LockedCustomer(1, 4L));
        customers.delete(1);
        verify(actor).require(Role.CASHIER);
        verify(accounts).retireCustomer(4);
        verify(repository).retire(1);
    }

    @Test
    void retirementRejectsOpenContractsAndTickets() {
        when(repository.lock(1)).thenReturn(new LockedCustomer(1, null));
        when(repository.hasCurrentContract(1)).thenReturn(true, false);
        when(repository.hasOpenTickets(1)).thenReturn(true);
        assertEquals(BillingError.ACTIVE_CONTRACT, assertThrows(Problem.class, () -> customers.delete(1)).error());
        assertEquals(QueueError.OPEN_TICKETS, assertThrows(Problem.class, () -> customers.delete(1)).error());
        verify(repository, never()).retire(anyLong());
    }

    @Test
    void suspensionBlocksTheAccountAndRejectsOpenTickets() {
        when(repository.lock(1)).thenReturn(new LockedCustomer(1, 4L));
        customers.changeStatus(1, CustomerStatus.INACTIVE);
        verify(accounts).changeCustomerAccess(4, false);
        when(repository.hasOpenTickets(1)).thenReturn(true);
        assertEquals(QueueError.OPEN_TICKETS, assertThrows(Problem.class,
            () -> customers.changeStatus(1, CustomerStatus.INACTIVE)).error());
        customers.changeStatus(1, CustomerStatus.ACTIVE);
        verify(repository).changeStatus(1, CustomerStatus.ACTIVE);
    }

    @Test
    void deniedActorCannotReachStorage() {
        doThrow(new Problem(CommonError.ACCESS_DENIED)).when(actor).require(Role.CASHIER);
        assertThrows(Problem.class, () -> customers.delete(1));
        verifyNoInteractions(repository);
    }
}
