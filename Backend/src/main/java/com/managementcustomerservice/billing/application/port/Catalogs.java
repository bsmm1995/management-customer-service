package com.managementcustomerservice.billing.application.port;

import com.managementcustomerservice.billing.application.MethodView;
import com.managementcustomerservice.billing.application.PlanDetails;
import com.managementcustomerservice.billing.application.PlanView;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;

public interface Catalogs {
    Page<PlanView> plans(Search search);

    long insertPlan(PlanDetails details);

    void updatePlan(long id, PlanDetails details);

    void retirePlan(long id);

    Page<MethodView> methods(Search search);

    long insertMethod(String name);

    void renameMethod(long id, String name);

    void retireMethod(long id);
}
