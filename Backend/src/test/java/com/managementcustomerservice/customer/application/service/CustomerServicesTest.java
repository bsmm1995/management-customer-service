package com.managementcustomerservice.customer.application.service;

import static com.managementcustomerservice.shared.domain.BusinessAssertions.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.managementcustomerservice.customer.application.dto.command.RegisterCustomerCommand;
import com.managementcustomerservice.customer.application.port.out.CustomerContractPort;
import com.managementcustomerservice.customer.application.port.out.CustomerRepositoryPort;
import com.managementcustomerservice.customer.domain.model.Customer;
import com.managementcustomerservice.customer.domain.model.CustomerDetails;
import com.managementcustomerservice.customer.domain.model.CustomerStatus;
import com.managementcustomerservice.identity.application.port.in.CustomerAccountUseCase;
import com.managementcustomerservice.queue.application.port.in.TicketIssuanceUseCase;
import com.managementcustomerservice.queue.domain.model.TicketType;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import com.managementcustomerservice.shared.domain.model.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class CustomerServicesTest {
    private static final UUID CUSTOMER = UUID.randomUUID();
    private static final UUID ACCOUNT = UUID.randomUUID();
    private static final CustomerDetails DETAILS = new CustomerDetails("Ana", "Mora", "0912345678", "ana@example.org",
        "0991234567", "Sample street and number 10", "Next to the sample park");
    @Mock
    private CustomerRepositoryPort customers;
    @Mock
    private CustomerContractPort contracts;
    @Mock
    private CustomerAccountUseCase accounts;
    @Mock
    private TicketIssuanceUseCase tickets;
    @Mock
    private CurrentUserPort currentUser;
    @InjectMocks
    private CustomerManagementService service;

    private static Customer customer(UUID account) {
        return Customer.builder().id(CUSTOMER).accountId(account).details(DETAILS).status(CustomerStatus.ACTIVE).build();
    }

    @Test
    void registrationCreatesAccountCustomerAndSubscriptionTicket() {
        when(accounts.open("customer01", DETAILS.email(), "Secret123")).thenReturn(ACCOUNT);
        when(customers.save(any())).thenReturn(CUSTOMER);
        UUID id = new CustomerRegistrationService(customers, accounts, tickets)
            .register(new RegisterCustomerCommand(DETAILS, "customer01", "Secret123"));
        assertThat(id).isEqualTo(CUSTOMER);
        verify(tickets).issue(CUSTOMER, TicketType.SUBSCRIPTION);
    }

    @Test
    void deactivationBlocksTheLogin() {
        when(customers.findForUpdate(CUSTOMER)).thenReturn(Optional.of(customer(ACCOUNT)));
        service.changeStatus(CUSTOMER, CustomerStatus.INACTIVE);
        verify(accounts).changeAccess(ACCOUNT, false);
    }

    @Test
    void counterCustomerHasNoLoginToChange() {
        when(customers.findForUpdate(CUSTOMER)).thenReturn(Optional.of(customer(null)));
        service.changeStatus(CUSTOMER, CustomerStatus.INACTIVE);
        service.retire(CUSTOMER);
        verifyNoInteractions(accounts);
        verify(customers).retire(CUSTOMER);
    }

    @Test
    void currentContractPreventsRetirement() {
        when(customers.findForUpdate(CUSTOMER)).thenReturn(Optional.of(customer(ACCOUNT)));
        when(contracts.hasCurrentContract(CUSTOMER)).thenReturn(true);
        assertRejected(CommonError.ACTIVE_CONTRACT, () -> service.retire(CUSTOMER));
        verify(customers, never()).retire(CUSTOMER);
        verifyNoInteractions(accounts);
    }

    @Test
    void everyOperationNeedsACashier() {
        doThrow(new BusinessException(CommonError.ACCESS_DENIED)).when(currentUser).requireAnyRole(Role.CASHIER);
        assertRejected(CommonError.ACCESS_DENIED, () -> service.create(DETAILS));
        assertRejected(CommonError.ACCESS_DENIED, () -> service.update(CUSTOMER, DETAILS));
        assertRejected(CommonError.ACCESS_DENIED, () -> service.search(new PageQuery(0, 10)));
        assertRejected(CommonError.ACCESS_DENIED, () -> service.findByIdentification("0912345678"));
        verifyNoInteractions(customers);
    }
}
