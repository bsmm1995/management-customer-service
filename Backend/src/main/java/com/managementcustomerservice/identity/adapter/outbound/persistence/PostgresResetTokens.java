package com.managementcustomerservice.identity.adapter.outbound.persistence;

import com.managementcustomerservice.identity.application.port.ResetTokens;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Database;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
class PostgresResetTokens implements ResetTokens {
    private final Database db;

    @Override
    public boolean store(String token, String email) {
        return db.update("""
            insert into password_reset select encode(sha256(convert_to(?,'UTF8')),'hex'),id,now()+interval '15 minutes'
            from staff where lower(email)=lower(?) and deleted_at is null and status='ACTIVE'
            on conflict(user_id) do update set digest=excluded.digest,expires_at=excluded.expires_at
            where password_reset.expires_at<now()+interval '14 minutes'
            """, token, email) == 1;
    }

    @Override
    public void discard(String token) {
        db.update("delete from password_reset where digest=encode(sha256(convert_to(?,'UTF8')),'hex')", token);
    }

    @Override
    public boolean consume(String token, String passwordHash) {
        return db.update("""
            with consumed as (delete from password_reset where digest=encode(sha256(convert_to(?,'UTF8')),'hex')
                and expires_at>now() returning user_id),
            revoked as (delete from sessions where user_id in (select user_id from consumed))
            update staff set password_hash=?,failures=0,locked_until=null
                where id in (select user_id from consumed) and deleted_at is null
            """, token, passwordHash) == 1;
    }
}
