package com.managementcustomerservice.queue.application.port.out;

import com.managementcustomerservice.queue.domain.model.CashRegister;

import java.util.Optional;
import java.util.UUID;

public interface CashRegisterRepositoryPort {
    Optional<CashRegister> findForUpdate(long id);

    Optional<CashRegister> findBySessionForUpdate(UUID sessionId);

    long save(CashRegister register);

    void retire(long id);

    void releaseCashier(long cashierId);
}
