package com.managementcustomerservice.queue.application.port.out;

import com.managementcustomerservice.queue.domain.model.CashRegister;

import java.util.Optional;
import java.util.UUID;

public interface CashRegisterRepositoryPort {
    Optional<CashRegister> findForUpdate(UUID id);

    Optional<CashRegister> findBySessionForUpdate(UUID sessionId);

    UUID save(CashRegister register);

    void retire(UUID id);

    void releaseCashier(UUID cashierId);
}
