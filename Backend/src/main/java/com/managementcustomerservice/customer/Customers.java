package com.managementcustomerservice.customer;

import com.managementcustomerservice.identity.application.Accounts;
import com.managementcustomerservice.shared.adapter.Actor;
import com.managementcustomerservice.shared.adapter.Database;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Problem;
import com.managementcustomerservice.queue.application.CounterPort;
import com.managementcustomerservice.queue.domain.TicketType;
import contract.model.CustomerInput;
import contract.model.Registration;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.time.Instant;
import java.util.function.Supplier;

@Service
@Transactional
public class Customers {
    private final EntityManager em;
    private final Actor actor;
    private final Accounts accounts;
    private final Database db;
    private final CounterPort counters;

    public Customers(EntityManager em, Actor actor, Accounts accounts, Database db, CounterPort counters) {
        this.counters = counters;
        this.em = em;
        this.actor = actor;
        this.accounts = accounts;
        this.db = db;
    }

    public long create(CustomerInput input) {
        actor.require("CASHIER");
        return persist(() -> {
            CustomerEntity customer = new CustomerEntity();
            update(customer, input);
            em.persist(customer);
            em.flush();
            return customer.id;
        });
    }

    public long register(Registration input) {
        long userId = accounts.customer(input.getUsername(), input.getEmail(), input.getPassword());
        CustomerEntity customer = new CustomerEntity();
        customer.userId = userId;
        customer.update(input.getFirstName(), input.getLastName(), input.getIdentification(), input.getEmail(),
            input.getPhone(), input.getAddress(), input.getAddressReference());
        persist(() -> {
            em.persist(customer);
            em.flush();
            return customer.id;
        });
        counters.issue(customer.id, TicketType.SUBSCRIPTION);
        return customer.id;
    }

    @Transactional(readOnly = true)
    public Page<CustomerView> search(int page, int size, String text) {
        actor.require("CASHIER");
        Search search = new Search(page, size, null);
        String pattern = pattern(text);
        String filter = " from CustomerEntity c where (c.firstName || ' ' || c.lastName) ilike :pattern escape '!'";
        long total = em.createQuery("select count(c)" + filter, Long.class)
            .setParameter("pattern", pattern).getSingleResult();
        var rows = em.createQuery("select c" + filter + " order by c.id desc", CustomerEntity.class)
            .setParameter("pattern", pattern).setFirstResult(search.offset()).setMaxResults(search.size())
            .getResultList().stream().map(CustomerEntity::view).toList();
        return new Page<>(rows, search.page(), search.size(), total);
    }

    @Transactional(readOnly = true)
    public CustomerView lookup(String identification) {
        actor.require("CASHIER");
        return em.createQuery("select c from CustomerEntity c where c.deletedAt is null and c.identification = :id", CustomerEntity.class)
            .setParameter("id", identification).getResultStream().findFirst().orElseThrow(Problem::missing).view();
    }

    public void edit(long id, CustomerInput input) {
        actor.require("CASHIER");
        persist(() -> {
            update(activeLocked(id), input);
            em.flush();
            return null;
        });
    }

    public void delete(long id) {
        actor.require("CASHIER");
        CustomerEntity customer = activeLocked(id);
        boolean open = db.exists("""
            select exists(select 1 from contracts where customer_id=? and deleted_at is null
            and status in ('ACTIVE','RENEWED'))
            """, id);
        Problem.require(!open, "CONFLICT");
        Problem.require(!db.exists("""
            select exists(select 1 from tickets where customer_id=? and deleted_at is null
            and status in ('WAITING','IN_PROGRESS'))
            """, id), "CONFLICT");
        customer.deletedAt = Instant.now();
        em.flush();
    }

    private CustomerEntity activeLocked(long id) {
        CustomerEntity customer = em.find(CustomerEntity.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (customer == null || customer.deletedAt != null) throw Problem.missing();
        return customer;
    }

    static String pattern(String text) {
        return text == null ? "%" : "%" + text.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }

    private static <T> T persist(Supplier<T> operation) {
        try {
            return operation.get();
        } catch (PersistenceException ex) {
            for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException sql && "23505".equals(sql.getSQLState()))
                    throw new Problem(409, "CONFLICT");
            }
            throw ex;
        }
    }

    private static void update(CustomerEntity customer, CustomerInput input) {
        customer.update(input.getFirstName(), input.getLastName(), input.getIdentification(), input.getEmail(),
            input.getPhone(), input.getAddress(), input.getAddressReference());
    }
}
