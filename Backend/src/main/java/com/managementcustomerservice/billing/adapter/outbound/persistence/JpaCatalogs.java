package com.managementcustomerservice.billing.adapter.outbound.persistence;

import com.managementcustomerservice.billing.application.MethodView;
import com.managementcustomerservice.billing.application.PlanDetails;
import com.managementcustomerservice.billing.application.PlanView;
import com.managementcustomerservice.billing.application.port.Catalogs;
import com.managementcustomerservice.billing.domain.BillingError;
import com.managementcustomerservice.shared.adapter.outbound.persistence.AuditableEntity;
import com.managementcustomerservice.shared.adapter.outbound.persistence.EntityStore;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Filter;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.BusinessDay;
import com.managementcustomerservice.shared.domain.Problem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
class JpaCatalogs implements Catalogs {
    private static final String NAME = "e.name";
    private final EntityStore store;
    private final BillingEntityMapper mapper;

    @Override
    public Page<PlanView> plans(Search search) {
        return store.page(ServiceEntity.class, Filter.active().matching(NAME, search), search, mapper::toView);
    }

    @Override
    public long insertPlan(PlanDetails details) {
        var plan = new ServiceEntity();
        mapper.apply(details, plan);
        return store.insert(plan);
    }

    @Override
    public void updatePlan(long id, PlanDetails details) {
        mapper.apply(details, store.locked(ServiceEntity.class, id));
        store.save();
    }

    @Override
    public void retirePlan(long id) {
        retire(store.locked(ServiceEntity.class, id), "e.service.id = :id");
    }

    @Override
    public Page<MethodView> methods(Search search) {
        return store.page(MethodEntity.class, Filter.active().matching(NAME, search), search, mapper::toView);
    }

    @Override
    public long insertMethod(String name) {
        var method = new MethodEntity();
        method.setName(name);
        return store.insert(method);
    }

    @Override
    public void renameMethod(long id, String name) {
        store.locked(MethodEntity.class, id).setName(name);
        store.save();
    }

    @Override
    public void retireMethod(long id) {
        retire(store.locked(MethodEntity.class, id), "e.method.id = :id");
    }

    private void retire(AuditableEntity entity, String reference) {
        var contracts = Filter.active().and(reference, "id", entity.getId())
            .and("e.endDate >= :today", "today", BusinessDay.today())
            .and("e.status in (ACTIVE, RENEWED)");
        Problem.require(!store.exists(ContractEntity.class, contracts), BillingError.CATALOG_IN_USE);
        store.retire(entity);
    }
}
