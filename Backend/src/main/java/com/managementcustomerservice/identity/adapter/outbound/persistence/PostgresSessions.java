package com.managementcustomerservice.identity.adapter.outbound.persistence;

import com.managementcustomerservice.identity.application.port.SessionRepository;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Database;
import com.managementcustomerservice.shared.domain.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class PostgresSessions implements SessionRepository {
    private final Database db;

    @Override
    public void open(UUID session, long user, Instant expiry) {
        db.change("insert into sessions(id,user_id,expires_at) values(?,?,?)", session, user, Timestamp.from(expiry));
    }

    @Override
    public void close(UUID session) {
        db.change("delete from sessions where id=?", session);
    }

    @Override
    public boolean isActive(UUID session, long user, Role role) {
        return db.exists("""
            select exists(select 1 from sessions s join staff u on u.id=s.user_id
            where s.id=? and s.expires_at>now() and u.id=? and u.role=? and u.status='ACTIVE'
            and u.deleted_at is null)
            """, session, user, role.name());
    }

    @Override
    public void revokeAccess(long user) {
        db.update("delete from sessions where user_id=?", user);
        db.update("delete from password_reset where user_id=?", user);
    }
}
