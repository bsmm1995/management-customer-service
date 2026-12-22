package com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.audit;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionExecution;
import org.springframework.transaction.TransactionExecutionListener;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

/**
 * Tells PostgreSQL who starts each transaction, so the audit triggers never depend on a use case remembering it.
 */
@Component
@RequiredArgsConstructor
class AuditContextListener implements TransactionExecutionListener {
    private static final String SYSTEM = new UUID(0, 0).toString();
    private final JdbcTemplate jdbc;

    @Override
    public void afterBegin(TransactionExecution transaction, @Nullable Throwable failure) {
        if (failure != null) return;
        jdbc.queryForList("select set_config('app.actor',?,true), set_config('app.ip',?,true)", actor(), address());
    }

    private static String actor() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getPrincipal() instanceof Jwt token ? token.getSubject() : SYSTEM;
    }

    private static String address() {
        return RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes
            ? withoutZone(attributes.getRequest().getRemoteAddr()) : "";
    }

    /**
     * PostgreSQL does not accept the interface suffix of link-local IPv6 addresses.
     */
    private static String withoutZone(String address) {
        return address.replaceFirst("%.*", "");
    }
}
