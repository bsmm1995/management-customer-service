package com.managementcustomerservice.reporting.application.dto;

public record DashboardMetricsView(long active, long inactive, long blocked, long registers, long cashiers,
                                   long managers, long attended) {
}
