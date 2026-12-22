package com.managementcustomerservice.billing.application.service;

import com.managementcustomerservice.billing.application.dto.view.PaymentView;
import com.managementcustomerservice.billing.application.port.in.PaymentUseCase;
import com.managementcustomerservice.billing.application.port.out.ContractRepositoryPort;
import com.managementcustomerservice.billing.application.port.out.PaymentRepositoryPort;
import com.managementcustomerservice.billing.domain.model.Money;
import com.managementcustomerservice.billing.domain.model.Payment;
import com.managementcustomerservice.queue.application.port.in.TicketCompletionUseCase;
import com.managementcustomerservice.queue.domain.model.TicketType;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class PaymentService implements PaymentUseCase {
    private final PaymentRepositoryPort payments;
    private final ContractRepositoryPort contracts;
    private final TicketCompletionUseCase tickets;
    private final CurrentUserPort currentUser;
    private final Clock clock;

    @Override
    public UUID pay(UUID contractId, UUID ticketId, BigDecimal amount) {
        currentUser.requireAnyRole(Role.CASHIER);
        var contract = contracts.findForUpdate(contractId).orElseThrow(BusinessException::notFound);
        var payment = new Payment(contractId, ticketId, new Money(amount));
        contract.requirePayable(payment.amount(), LocalDate.now(clock));
        tickets.complete(ticketId, TicketType.PAYMENT, contract.getCustomerId());
        return payments.save(payment);
    }

    @Override
    public void voidPayment(UUID id) {
        currentUser.requireAnyRole(Role.ADMIN);
        payments.retire(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<PaymentView> list(PageQuery query) {
        currentUser.requireAnyRole(Role.CASHIER, Role.ADMIN);
        return payments.search(query);
    }
}
