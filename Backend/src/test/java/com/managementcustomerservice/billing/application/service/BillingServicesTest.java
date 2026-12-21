package com.managementcustomerservice.billing.application.service;

import static com.managementcustomerservice.shared.domain.BusinessAssertions.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.managementcustomerservice.billing.application.port.out.ContractRepositoryPort;
import com.managementcustomerservice.billing.application.port.out.PaymentMethodRepositoryPort;
import com.managementcustomerservice.billing.application.port.out.PaymentRepositoryPort;
import com.managementcustomerservice.billing.application.port.out.ServicePlanRepositoryPort;
import com.managementcustomerservice.billing.domain.exception.BillingError;
import com.managementcustomerservice.billing.domain.model.Contract;
import com.managementcustomerservice.billing.domain.model.ContractStatus;
import com.managementcustomerservice.billing.domain.model.ContractTerms;
import com.managementcustomerservice.billing.domain.model.Money;
import com.managementcustomerservice.billing.domain.model.Payment;
import com.managementcustomerservice.customer.application.port.in.CustomerDirectoryUseCase;
import com.managementcustomerservice.queue.application.port.in.TicketCompletionUseCase;
import com.managementcustomerservice.queue.domain.model.TicketType;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.CommonError;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class BillingServicesTest {
    private static final LocalDate TODAY = LocalDate.of(2030, 1, 1);
    private static final Clock CLOCK = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
    @Mock
    private ContractRepositoryPort contracts;
    @Mock
    private ServicePlanRepositoryPort plans;
    @Mock
    private PaymentMethodRepositoryPort methods;
    @Mock
    private PaymentRepositoryPort payments;
    @Mock
    private CustomerDirectoryUseCase customers;
    @Mock
    private TicketCompletionUseCase tickets;
    @Mock
    private CurrentUserPort currentUser;
    @Captor
    private ArgumentCaptor<Contract> saved;
    private ContractService contractService;
    private PaymentService paymentService;

    @BeforeEach
    void createServices() {
        contractService = new ContractService(contracts, plans, methods, customers, tickets, currentUser, CLOCK);
        paymentService = new PaymentService(payments, contracts, tickets, currentUser, CLOCK);
    }

    private void storedContract() {
        when(contracts.findForUpdate(9)).thenReturn(Optional.of(Contract.builder().id(9L).customerId(1).serviceId(2)
            .methodId(3).startDate(TODAY).endDate(TODAY.plusYears(1)).status(ContractStatus.ACTIVE).build()));
    }

    @Test
    void signingConsumesTheSubscriptionTicket() {
        when(contracts.save(any())).thenReturn(9L);
        assertThat(contractService.sign(4, new ContractTerms(1, 2, 3, TODAY.plusYears(1)))).isEqualTo(9);
        verify(tickets).complete(4, TicketType.SUBSCRIPTION, 1);
        verify(customers).requireActive(1);
        verify(plans).requireAvailable(2);
        verify(methods).requireAvailable(3);
    }

    @Test
    void invalidTermsNeverTouchTheTicket() {
        var terms = new ContractTerms(1, 2, 3, TODAY);
        assertRejected(BillingError.INVALID_END_DATE, () -> contractService.sign(4, terms));
        verifyNoInteractions(tickets, contracts);
    }

    @Test
    void planChangeStoresTheReplacedContractAndItsRenewal() {
        storedContract();
        when(contracts.save(any())).thenReturn(9L, 10L);
        assertThat(contractService.changePlan(9, 4, 5)).isEqualTo(10);
        verify(contracts, times(2)).save(saved.capture());
        assertThat(saved.getAllValues()).extracting(Contract::getStatus)
            .containsExactly(ContractStatus.REPLACED, ContractStatus.RENEWED);
        verify(tickets).complete(4, TicketType.CHANGE_PLAN, 1);
    }

    @Test
    void methodChangeAndCancellationUseTheirOwnTicketType() {
        storedContract();
        contractService.changePaymentMethod(9, 4, 6);
        contractService.cancel(9, 5);
        verify(tickets).complete(4, TicketType.CHANGE_METHOD, 1);
        verify(tickets).complete(5, TicketType.CANCELLATION, 1);
    }

    @Test
    void currentContractIsNotArchived() {
        storedContract();
        assertRejected(CommonError.ACTIVE_CONTRACT, () -> contractService.archive(9));
        verify(contracts, never()).retire(9);
    }

    @Test
    void paymentConsumesItsTicket() {
        storedContract();
        when(payments.save(new Payment(9, 4, new Money(BigDecimal.TEN)))).thenReturn(11L);
        assertThat(paymentService.pay(9, 4, BigDecimal.TEN)).isEqualTo(11);
        verify(tickets).complete(4, TicketType.PAYMENT, 1);
    }

    @Test
    void invalidAmountNeverTouchesTheTicket() {
        storedContract();
        assertRejected(CommonError.VALIDATION_FAILED, () -> paymentService.pay(9, 4, BigDecimal.ZERO));
        verifyNoInteractions(tickets, payments);
    }

    @Test
    void catalogInUseIsNotRetired() {
        when(contracts.existsCurrentForService(2, TODAY)).thenReturn(true);
        when(contracts.existsCurrentForMethod(3, TODAY)).thenReturn(true);
        assertRejected(BillingError.CATALOG_IN_USE,
            () -> new ServicePlanService(plans, contracts, currentUser, CLOCK).retire(2));
        assertRejected(BillingError.CATALOG_IN_USE,
            () -> new PaymentMethodService(methods, contracts, currentUser, CLOCK).retire(3));
        verify(plans, never()).retire(2);
        verify(methods, never()).retire(3);
    }
}
