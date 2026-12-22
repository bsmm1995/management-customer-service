package com.managementcustomerservice.queue.application.port.in;

import com.managementcustomerservice.queue.application.dto.view.CashRegisterView;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

public interface CashRegisterUseCase {
    long create(String name);

    void rename(long id, String name);

    void retire(long id);

    void assignCashier(long id, long cashierId);

    void releaseCashier(long id, long cashierId);

    void open(long id);

    void close(long id);

    PageResult<CashRegisterView> list(PageQuery query);
}
