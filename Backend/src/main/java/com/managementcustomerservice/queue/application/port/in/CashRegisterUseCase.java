package com.managementcustomerservice.queue.application.port.in;

import com.managementcustomerservice.queue.application.dto.view.CashRegisterView;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.util.UUID;

public interface CashRegisterUseCase {
    UUID create(String name);

    void rename(UUID id, String name);

    void retire(UUID id);

    void assignCashier(UUID id, UUID cashierId);

    void releaseCashier(UUID id, UUID cashierId);

    void open(UUID id);

    void close(UUID id);

    PageResult<CashRegisterView> list(PageQuery query);
}
