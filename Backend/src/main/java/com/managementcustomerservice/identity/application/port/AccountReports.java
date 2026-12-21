package com.managementcustomerservice.identity.application.port;

import com.managementcustomerservice.identity.application.MenuItem;
import com.managementcustomerservice.shared.application.DateRange;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Role;

import java.util.Map;

public interface AccountReports {
    Page<MenuItem> menu(Search query, Role role);

    Map<String, Object> profile(long id);

    Map<String, Object> dashboard(DateRange range);
}
