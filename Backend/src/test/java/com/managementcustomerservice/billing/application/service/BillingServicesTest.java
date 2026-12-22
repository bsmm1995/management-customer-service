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
import com.managementcustomerservice.billing.domain.model.ServicePlan;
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
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class BillingServicesTest {
    private static final UUID CUSTOMER = UUID.randomUUID();
    private static final UUID PLAN = UUID.randomUUID();
    private static final UUID METHOD = UUID.randomUUID();
    private static final UUID TICKET = UUID.randomUUID();
    private static final UUID CONTRACT = UUID.randomUUID();
    private static final UUID RENEWAL = UUID.randomUUID();
    private static final UUID PAYMENT = UUID.randomUUID();
    private static final Money PRICE = new Money(BigDecimal.TEN);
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
        when(contracts.findForUpdate(CONTRACT)).thenReturn(Optional.of(Contract.builder().id(CONTRACT).customerId(CUSTOMER).serviceId(PLAN)
            .methodId(METHOD).monthlyPrice(PRICE).startDate(TODAY).endDate(TODAY.plusYears(1)).status(ContractStatus.ACTIVE).build()));
    }

    private static ServicePlan plan(Money price) {
        return new ServicePlan(PLAN, "Plan", "Home", "Router", 100, price);
    }

    @Test
    void signingConsumesTheSubscriptionTicketAndKeepsThePrice() {
        when(plans.requireAvailable(PLAN)).thenReturn(plan(PRICE));
        when(contracts.save(any())).thenReturn(CONTRACT);
        assertThat(contractService.sign(TICKET, new ContractTerms(CUSTOMER, PLAN, METHOD, TODAY.plusYears(1)))).isEqualTo(CONTRACT);
        verify(tickets).complete(TICKET, TicketType.SUBSCRIPTION, CUSTOMER);
        verify(customers).requireActive(CUSTOMER);
        verify(contracts).save(saved.capture());
        assertThat(saved.getValue().getMonthlyPrice()).isEqualTo(PRICE);
        verify(methods).requireAvailable(METHOD);
    }

    @Test
    void invalidTermsNeverTouchTheTicket() {
        var terms = new ContractTerms(CUSTOMER, PLAN, METHOD, TODAY);
        when(plans.requireAvailable(PLAN)).thenReturn(plan(PRICE));
        assertRejected(BillingError.INVALID_END_DATE, () -> contractService.sign(TICKET, terms));
        verifyNoInteractions(tickets, contracts);
    }

    @Test
    void planChangeStoresTheReplacedContractAndItsRenewal() {
        storedContract();
        var newPrice = new Money(BigDecimal.TWO);
        when(plans.requireAvailable(any())).thenReturn(plan(newPrice));
        when(contracts.save(any())).thenReturn(CONTRACT, RENEWAL);
        assertThat(contractService.changePlan(CONTRACT, TICKET, UUID.randomUUID())).isEqualTo(RENEWAL);
        verify(contracts, times(2)).save(saved.capture());
        assertThat(saved.getAllValues()).extracting(Contract::getStatus)
            .containsExactly(ContractStatus.REPLACED, ContractStatus.RENEWED);
        assertThat(saved.getAllValues()).extracting(Contract::getMonthlyPrice).containsExactly(PRICE, newPrice);
        verify(tickets).complete(TICKET, TicketType.CHANGE_PLAN, CUSTOMER);
    }

    @Test
    void methodChangeAndCancellationUseTheirOwnTicketType() {
        storedContract();
        contractService.changePaymentMethod(CONTRACT, TICKET, UUID.randomUUID());
        contractService.cancel(CONTRACT, TICKET);
        verify(tickets).complete(TICKET, TicketType.CHANGE_METHOD, CUSTOMER);
        verify(tickets).complete(TICKET, TicketType.CANCELLATION, CUSTOMER);
    }

    @Test
    void currentContractIsNotArchived() {
        storedContract();
        assertRejected(CommonError.ACTIVE_CONTRACT, () -> contractService.archive(CONTRACT));
        verify(contracts, never()).retire(CONTRACT);
    }

    @Test
    void paymentConsumesItsTicket() {
        storedContract();
        when(payments.save(new Payment(CONTRACT, TICKET, new Money(BigDecimal.TEN)))).thenReturn(PAYMENT);
        assertThat(paymentService.pay(CONTRACT, TICKET, BigDecimal.TEN)).isEqualTo(PAYMENT);
        verify(tickets).complete(TICKET, TicketType.PAYMENT, CUSTOMER);
    }

    @Test
    void invalidAmountNeverTouchesTheTicket() {
        storedContract();
        assertRejected(CommonError.VALIDATION_FAILED, () -> paymentService.pay(CONTRACT, TICKET, BigDecimal.ZERO));
        assertRejected(BillingError.AMOUNT_MISMATCH, () -> paymentService.pay(CONTRACT, TICKET, new BigDecimal("9.99")));
        verifyNoInteractions(tickets, payments);
    }

    @Test
    void catalogInUseIsNotRetired() {
        when(contracts.existsCurrentForService(PLAN, TODAY)).thenReturn(true);
        when(contracts.existsCurrentForMethod(METHOD, TODAY)).thenReturn(true);
        assertRejected(BillingError.CATALOG_IN_USE,
            () -> new ServicePlanService(plans, contracts, currentUser, CLOCK).retire(PLAN));
        assertRejected(BillingError.CATALOG_IN_USE,
            () -> new PaymentMethodService(methods, contracts, currentUser, CLOCK).retire(METHOD));
        verify(plans, never()).retire(PLAN);
        verify(methods, never()).retire(METHOD);
    }
}
