package com.managementcustomerservice.shared.adapter.outbound.security;

import com.managementcustomerservice.shared.adapter.outbound.persistence.Database;
import com.managementcustomerservice.shared.application.port.CurrentActor;
import com.managementcustomerservice.shared.domain.CommonError;
import com.managementcustomerservice.shared.domain.Problem;
import com.managementcustomerservice.shared.domain.Role;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class SecurityContextActor implements CurrentActor {
    private final Database db;
    private final HttpServletRequest request;

    private Jwt jwt() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt token) return token;
        throw new Problem(CommonError.UNAUTHORIZED);
    }

    @Override
    public UUID session() {
        String id = jwt().getId();
        assert id != null;
        return UUID.fromString(id);
    }

    @Override
    public long id() {
        String subject = jwt().getSubject();
        assert subject != null;
        return Long.parseLong(subject);
    }

    @Override
    public Role role() {
        return Role.valueOf(jwt().getClaimAsString(TokenClaims.ROLE));
    }

    @Override
    public void require(Role... roles) {
        if (!Set.of(roles).contains(role())) throw new Problem(CommonError.ACCESS_DENIED);
        audit(id());
    }

    @Override
    public void audit(long user) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            db.one("select set_config('app.actor',?,true) actor, set_config('app.ip',?,true) ip",
                Long.toString(user), request.getRemoteAddr());
        }
    }
}
