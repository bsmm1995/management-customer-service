package com.managementcustomerservice.billing.application.port.out;

import com.managementcustomerservice.billing.application.dto.view.ContractView;
import com.managementcustomerservice.billing.domain.model.Contract;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface ContractRepositoryPort {
    Optional<Contract> findForUpdate(UUID id);

    UUID save(Contract contract);

    void retire(UUID id);

    boolean existsCurrentForCustomer(UUID customerId, LocalDate today);

    boolean existsCurrentForService(UUID serviceId, LocalDate today);

    boolean existsCurrentForMethod(UUID methodId, LocalDate today);

    PageResult<ContractView> search(PageQuery query, UUID customerId);
}
