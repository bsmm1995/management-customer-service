package com.managementcustomerservice.queue.adapter.outbound.persistence;

import com.managementcustomerservice.queue.application.port.RegisterRepository;
import com.managementcustomerservice.shared.adapter.outbound.persistence.EntityStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
class JpaRegisters implements RegisterRepository {
    private final EntityStore store;

    @Override
    public long insert(String name) {
        var register = new RegisterEntity();
        register.setName(name);
        return store.insert(register);
    }

    @Override
    public void rename(long id, String name) {
        store.locked(RegisterEntity.class, id).setName(name);
        store.save();
    }

    @Override
    public void retire(long id) {
        store.retire(store.locked(RegisterEntity.class, id));
    }
}
