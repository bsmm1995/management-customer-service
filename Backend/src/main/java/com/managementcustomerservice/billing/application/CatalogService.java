package com.managementcustomerservice.billing.application;

import com.managementcustomerservice.billing.application.port.Catalogs;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.application.port.CurrentActor;
import com.managementcustomerservice.shared.domain.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CatalogService {
    private final Catalogs catalogs;
    private final CurrentActor actor;

    @Transactional(readOnly = true)
    public Page<PlanView> services(Search query) {
        return catalogs.plans(query);
    }

    public long createService(PlanDetails details) {
        actor.require(Role.ADMIN);
        return catalogs.insertPlan(details);
    }

    public void editService(long id, PlanDetails details) {
        actor.require(Role.ADMIN);
        catalogs.updatePlan(id, details);
    }

    public void deleteService(long id) {
        actor.require(Role.ADMIN);
        catalogs.retirePlan(id);
    }

    @Transactional(readOnly = true)
    public Page<MethodView> methods(Search query) {
        return catalogs.methods(query);
    }

    public long createMethod(String name) {
        actor.require(Role.ADMIN);
        return catalogs.insertMethod(name);
    }

    public void editMethod(long id, String name) {
        actor.require(Role.ADMIN);
        catalogs.renameMethod(id, name);
    }

    public void deleteMethod(long id) {
        actor.require(Role.ADMIN);
        catalogs.retireMethod(id);
    }
}
