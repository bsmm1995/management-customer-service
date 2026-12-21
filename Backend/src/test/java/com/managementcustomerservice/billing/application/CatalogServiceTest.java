package com.managementcustomerservice.billing.application;

import com.managementcustomerservice.billing.application.port.Catalogs;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.application.port.CurrentActor;
import com.managementcustomerservice.shared.domain.CommonError;
import com.managementcustomerservice.shared.domain.Problem;
import com.managementcustomerservice.shared.domain.Role;
import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CatalogServiceTest {
    private static final PlanDetails PLAN = new PlanDetails("Fiber 200", "Residential", "Router", 200, BigDecimal.TEN);
    private final Catalogs catalogs = mock(Catalogs.class);
    private final CurrentActor actor = mock(CurrentActor.class);
    private final CatalogService service = new CatalogService(catalogs, actor);

    @Test
    void onlyAdministratorsChangeCatalogs() {
        doThrow(new Problem(CommonError.ACCESS_DENIED)).when(actor).require(Role.ADMIN);
        Stream.<Executable>of(() -> service.createService(PLAN), () -> service.editService(1, PLAN),
            () -> service.deleteService(1), () -> service.createMethod("Cash"), () -> service.editMethod(1, "Cash"),
            () -> service.deleteMethod(1)).forEach(change -> assertThrows(Problem.class, change));
        verifyNoInteractions(catalogs);
    }

    @Test
    void everyRoleCanBrowseCatalogs() {
        var query = new Search(0, 10, null);
        service.services(query);
        service.methods(query);
        verify(catalogs).plans(query);
        verify(catalogs).methods(query);
        verifyNoInteractions(actor);
    }

    @Test
    void administratorChangesReachTheRepository() {
        when(catalogs.insertPlan(PLAN)).thenReturn(4L);
        when(catalogs.insertMethod("Cash")).thenReturn(5L);
        assertEquals(4, service.createService(PLAN));
        assertEquals(5, service.createMethod("Cash"));
        service.editService(4, PLAN);
        service.editMethod(5, "Card");
        service.deleteService(4);
        service.deleteMethod(5);
        verify(catalogs).updatePlan(4, PLAN);
        verify(catalogs).renameMethod(5, "Card");
        verify(catalogs).retirePlan(4);
        verify(catalogs).retireMethod(5);
    }
}
