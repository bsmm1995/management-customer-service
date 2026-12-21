package com.managementcustomerservice.shared.adapter;

import com.managementcustomerservice.shared.domain.Problem;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Set;
import java.util.UUID;

@Component
public class Actor {
    private final Database db;
    private final HttpServletRequest request;

    public Actor(Database db, HttpServletRequest request) {
        this.db = db;
        this.request = request;
    }

    private Jwt jwt() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt token) return token;
        throw new Problem(401, "UNAUTHORIZED");
    }

    public UUID session() {
        return UUID.fromString(jwt().getId());
    }

    public long id() {
        return Long.parseLong(jwt().getSubject());
    }

    public String role() {
        return jwt().getClaimAsString("role");
    }

    public void require(String... roles) {
        if (!Set.of(roles).contains(role())) throw new Problem(403, "ACCESS_DENIED");
        audit(id());
    }

    public void audit(long user) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            db.one("select set_config('app.actor',?,true) actor, set_config('app.ip',?,true) ip",
                Long.toString(user), request.getRemoteAddr());
        }
    }
}
