package com.managementcustomerservice.billing.application.port.out;

import com.managementcustomerservice.billing.application.dto.view.ContractView;
import com.managementcustomerservice.billing.domain.model.Contract;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.time.LocalDate;
import java.util.Optional;

public interface ContractRepositoryPort {
    Optional<Contract> findForUpdate(long id);

    long save(Contract contract);

    void retire(long id);

    boolean existsCurrentForCustomer(long customerId, LocalDate today);

    boolean existsCurrentForService(long serviceId, LocalDate today);

    boolean existsCurrentForMethod(long methodId, LocalDate today);

    PageResult<ContractView> search(PageQuery query, Long customerId);
}
