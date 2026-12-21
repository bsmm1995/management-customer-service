package com.managementcustomerservice.billing.application;

import com.managementcustomerservice.billing.domain.Agreement;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public interface Ledger {
    enum View { SERVICES, METHODS, CONTRACTS, PAYMENTS }
    Page<Map<String,Object>> list(View view, Search search);
    void complete(long ticket, String type, long customer, long cashier, UUID session);
    Agreement current(long id);
    long create(Agreement agreement, Long previous);
    void replace(long id);
    void method(long id, long method);
    void cancel(long id);
    void archive(long id);
    long record(long id, long ticket, BigDecimal amount);
}
