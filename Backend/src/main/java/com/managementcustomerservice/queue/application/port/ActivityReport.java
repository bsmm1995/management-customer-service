package com.managementcustomerservice.queue.application.port;

import com.managementcustomerservice.queue.application.ActivityView;
import com.managementcustomerservice.queue.domain.ActivityGroup;
import com.managementcustomerservice.shared.application.DateRange;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;

public interface ActivityReport {
    Page<ActivityView> completedTickets(ActivityGroup group, DateRange range, Search query);
}
