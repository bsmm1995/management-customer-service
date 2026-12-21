package com.managementcustomerservice.customer.adapter.outbound.persistence;

import com.managementcustomerservice.customer.application.CustomerDetails;
import com.managementcustomerservice.customer.application.CustomerView;
import com.managementcustomerservice.customer.application.port.CustomerRepository;
import com.managementcustomerservice.customer.domain.CustomerStatus;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Database;
import com.managementcustomerservice.shared.adapter.outbound.persistence.EntityStore;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Filter;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
class JpaCustomers implements CustomerRepository {
    private final EntityStore store;
    private final Database db;
    private final CustomerEntityMapper mapper;

    @Override
    public long insert(CustomerDetails details, Long accountId) {
        var customer = new CustomerEntity();
        customer.setUserId(accountId);
        mapper.apply(details, customer);
        return store.insert(customer);
    }

    @Override
    public Page<CustomerView> search(Search query) {
        return store.page(CustomerEntity.class, Filter.active().matching("(e.firstName || ' ' || e.lastName)", query),
            query, mapper::toView);
    }

    @Override
    public Optional<CustomerView> findByIdentification(String identification) {
        return store.first(CustomerEntity.class, Filter.active().and("e.identification = :value", "value", identification),
            LockModeType.NONE).map(mapper::toView);
    }

    @Override
    public LockedCustomer lock(long id) {
        return new LockedCustomer(id, locked(id).getUserId());
    }

    @Override
    public void update(long id, CustomerDetails details) {
        mapper.apply(details, locked(id));
        store.save();
    }

    @Override
    public void changeStatus(long id, CustomerStatus status) {
        locked(id).setStatus(status);
        store.save();
    }

    @Override
    public void retire(long id) {
        store.retire(locked(id));
    }

    @Override
    public boolean hasCurrentContract(long id) {
        return db.exists("""
            select exists(select 1 from contracts where customer_id=? and deleted_at is null
            and status in ('ACTIVE','RENEWED') and end_date>=(now() at time zone 'America/Guayaquil')::date)
            """, id);
    }

    @Override
    public boolean hasOpenTickets(long id) {
        return db.exists("""
            select exists(select 1 from tickets where customer_id=? and deleted_at is null
            and status in ('WAITING','IN_PROGRESS'))
            """, id);
    }

    private CustomerEntity locked(long id) {
        return store.locked(CustomerEntity.class, id);
    }
}
