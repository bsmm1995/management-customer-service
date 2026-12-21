package com.managementcustomerservice.shared.adapter.outbound.persistence;

import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Problem;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class EntityStore {
    private final EntityManager em;

    public long insert(AuditableEntity entity) {
        em.persist(entity);
        em.flush();
        return entity.getId();
    }

    /**
     * Pending changes reach the database here, so constraint failures surface inside the use case.
     */
    public void save() {
        em.flush();
    }

    public void retire(AuditableEntity entity) {
        entity.retire();
        em.flush();
    }

    public <T extends AuditableEntity> T reference(Class<T> type, long id) {
        return em.getReference(type, id);
    }

    public <T extends AuditableEntity> T locked(Class<T> type, long id) {
        return find(type, id, LockModeType.PESSIMISTIC_WRITE);
    }

    /**
     * Keeps the row from being retired while another record starts to reference it.
     */
    public <T extends AuditableEntity> T shared(Class<T> type, long id) {
        return find(type, id, LockModeType.PESSIMISTIC_READ);
    }

    private <T extends AuditableEntity> T find(Class<T> type, long id, LockModeType mode) {
        var entity = em.find(type, id, mode);
        if (entity == null || entity.getDeletedAt() != null) throw Problem.missing();
        return entity;
    }

    public <T extends AuditableEntity> Optional<T> first(Class<T> type, Filter filter, LockModeType mode) {
        var query = em.createQuery("select e from " + type.getSimpleName() + " e where " + filter.condition(), type);
        filter.parameters().forEach(query::setParameter);
        return query.setLockMode(mode).setMaxResults(1).getResultStream().findFirst();
    }

    public boolean exists(Class<? extends AuditableEntity> type, Filter filter) {
        return count(type, filter) > 0;
    }

    private long count(Class<? extends AuditableEntity> type, Filter filter) {
        var query = em.createQuery("select count(e) from " + type.getSimpleName() + " e where " + filter.condition(), Long.class);
        filter.parameters().forEach(query::setParameter);
        return query.getSingleResult();
    }

    public <T extends AuditableEntity, R> Page<R> page(Class<T> type, String fetch, Filter filter, Search search,
                                                       Function<T, R> view) {
        var query = em.createQuery("select e from " + type.getSimpleName() + " e " + fetch + " where "
            + filter.condition() + " order by e.id desc", type);
        filter.parameters().forEach(query::setParameter);
        var rows = query.setFirstResult(search.offset()).setMaxResults(search.size()).getResultList().stream()
            .map(view).toList();
        return new Page<>(rows, search.page(), search.size(), count(type, filter));
    }

    public <T extends AuditableEntity, R> Page<R> page(Class<T> type, Filter filter, Search search, Function<T, R> view) {
        return page(type, "", filter, search, view);
    }
}
