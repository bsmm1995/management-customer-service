package com.managementcustomerservice.billing.domain.model;

import static com.managementcustomerservice.shared.domain.BusinessAssertions.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import com.managementcustomerservice.billing.domain.exception.BillingError;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

class ContractRulesTest {
    private static final UUID CONTRACT = UUID.randomUUID();
    private static final UUID CUSTOMER = UUID.randomUUID();
    private static final UUID PLAN = UUID.randomUUID();
    private static final UUID NEXT_PLAN = UUID.randomUUID();
    private static final UUID METHOD = UUID.randomUUID();
    private static final UUID NEXT_METHOD = UUID.randomUUID();
    private static final Money PRICE = new Money(new BigDecimal("19.99"));
    private static final Money NEXT_PRICE = new Money(new BigDecimal("29.99"));
    private static final LocalDate TODAY = LocalDate.of(2030, 1, 1);
    private static final LocalDate END = TODAY.plusYears(1);

    private static Contract contract(ContractStatus status, LocalDate end) {
        return Contract.builder().id(CONTRACT).customerId(CUSTOMER).serviceId(PLAN).methodId(METHOD).monthlyPrice(PRICE).startDate(TODAY.minusYears(1))
            .endDate(end).status(status).build();
    }

    // Requests bring their own instance, so the rules must compare values and not references.
    private static UUID sameValue(UUID id) {
        return UUID.fromString(id.toString());
    }

    @Test
    void signsFromTodayUntilAFutureDate() {
        var contract = Contract.sign(new ContractTerms(CUSTOMER, PLAN, METHOD, TODAY.plusDays(1)), PRICE, TODAY);
        assertThat(contract.getStatus()).isEqualTo(ContractStatus.ACTIVE);
        assertThat(contract.getStartDate()).isEqualTo(TODAY);
        assertThat(contract.getMonthlyPrice()).isEqualTo(PRICE);
        assertRejected(BillingError.INVALID_END_DATE, () -> Contract.sign(new ContractTerms(CUSTOMER, PLAN, METHOD, TODAY), PRICE, TODAY));
    }

    @Test
    void renewalReplacesTheContractAndKeepsItsTerms() {
        var contract = contract(ContractStatus.ACTIVE, END);
        var renewal = contract.renewWith(NEXT_PLAN, NEXT_PRICE, TODAY);
        assertThat(contract.getStatus()).isEqualTo(ContractStatus.REPLACED);
        assertThat(renewal).extracting(Contract::getCustomerId, Contract::getServiceId, Contract::getMethodId,
            Contract::getPreviousId, Contract::getStartDate, Contract::getEndDate, Contract::getStatus,
            Contract::getMonthlyPrice)
            .containsExactly(CUSTOMER, NEXT_PLAN, METHOD, CONTRACT, TODAY, END, ContractStatus.RENEWED, NEXT_PRICE);
    }

    @Test
    void changesNeedADifferentTarget() {
        assertRejected(BillingError.SAME_SERVICE, () -> contract(ContractStatus.ACTIVE, END).renewWith(sameValue(PLAN), PRICE, TODAY));
        assertRejected(BillingError.SAME_PAYMENT_METHOD,
            () -> contract(ContractStatus.ACTIVE, END).changePaymentMethod(sameValue(METHOD), TODAY));
        var contract = contract(ContractStatus.RENEWED, END);
        contract.changePaymentMethod(NEXT_METHOD, TODAY);
        assertThat(contract.getMethodId()).isEqualTo(NEXT_METHOD);
    }

    @ParameterizedTest
    @EnumSource(value = ContractStatus.class, names = {"REPLACED", "CANCELLED"})
    void closedContractsCannotChange(ContractStatus status) {
        var contract = contract(status, END);
        assertRejected(BillingError.CONTRACT_NOT_CURRENT, () -> contract.renewWith(NEXT_PLAN, NEXT_PRICE, TODAY));
        assertRejected(BillingError.CONTRACT_NOT_CURRENT, () -> contract.changePaymentMethod(NEXT_METHOD, TODAY));
        assertRejected(BillingError.CONTRACT_NOT_CURRENT, () -> contract.cancel(TODAY));
        assertThatCode(() -> contract.ensureCanArchive(TODAY)).doesNotThrowAnyException();
    }

    @Test
    void contractIsCurrentThroughItsLastDay() {
        var contract = contract(ContractStatus.ACTIVE, TODAY);
        assertThatCode(() -> contract.requireCurrent(TODAY)).doesNotThrowAnyException();
        assertRejected(BillingError.CONTRACT_NOT_CURRENT, () -> contract.requireCurrent(TODAY.plusDays(1)));
        assertRejected(CommonError.ACTIVE_CONTRACT, () -> contract.ensureCanArchive(TODAY));
    }

    @Test
    void paymentCoversWholeMonthsOfTheAgreedPrice() {
        var contract = contract(ContractStatus.ACTIVE, END);
        for (String amount : new String[] {"19.99", "39.98"}) {
            assertThatCode(() -> contract.requirePayable(new Money(new BigDecimal(amount)), TODAY)).doesNotThrowAnyException();
        }
        for (String amount : new String[] {"0.01", "19.98", "20.00"}) {
            assertRejected(BillingError.AMOUNT_MISMATCH, () -> contract.requirePayable(new Money(new BigDecimal(amount)), TODAY));
        }
        assertRejected(BillingError.CONTRACT_NOT_CURRENT, () -> contract(ContractStatus.CANCELLED, END).requirePayable(PRICE, TODAY));
    }

    @Test
    void cancellationEndsToday() {
        var contract = contract(ContractStatus.ACTIVE, END);
        contract.cancel(TODAY);
        assertThat(contract.getStatus()).isEqualTo(ContractStatus.CANCELLED);
        assertThat(contract.getEndDate()).isEqualTo(TODAY);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "10000000", "9999999.991", "1.001"})
    void moneyRejectsUnsupportedAmounts(BigDecimal amount) {
        assertRejected(CommonError.VALIDATION_FAILED, () -> new Money(amount));
    }

    @Test
    void moneyKeepsCents() {
        assertThat(new Money(new BigDecimal("9999999.99")).amount()).isEqualByComparingTo("9999999.99");
        assertThat(new Money(new BigDecimal("5")).amount()).hasToString("5.00");
        assertRejected(CommonError.VALIDATION_FAILED, () -> new Money(null));
    }

    @Test
    void planNeedsSpeed() {
        var price = new Money(BigDecimal.TEN);
        assertThat(new ServicePlan(PLAN, "Plan", "Home", "Router", 1, price).speedMbps()).isEqualTo(1);
        assertRejected(CommonError.VALIDATION_FAILED, () -> new ServicePlan(PLAN, "Plan", "Home", "Router", 0, price));
    }
}
