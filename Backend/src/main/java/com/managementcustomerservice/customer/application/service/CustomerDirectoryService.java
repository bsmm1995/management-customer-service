package com.managementcustomerservice.customer.application.service;

import com.managementcustomerservice.customer.application.port.in.CustomerDirectoryUseCase;
import com.managementcustomerservice.customer.application.port.out.CustomerRepositoryPort;
import com.managementcustomerservice.customer.domain.model.Customer;
import com.managementcustomerservice.shared.domain.exception.BusinessException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
class CustomerDirectoryService implements CustomerDirectoryUseCase {
    private final CustomerRepositoryPort customers;

    @Override
    public void requireActive(long customerId) {
        customers.findForUpdate(customerId).filter(Customer::isActive).orElseThrow(BusinessException::notFound);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Long> findIdByAccount(long accountId) {
        return customers.findIdByAccount(accountId);
    }
}
