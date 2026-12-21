package com.managementcustomerservice.identity.application;

import com.managementcustomerservice.shared.adapter.Actor;
import com.managementcustomerservice.shared.adapter.Database;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Problem;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class Accounts {
    private static final String ADMIN = "ADMIN";
    private static final String MANAGER = "MANAGER";
    private final Database db;
    private final Actor actor;
    private final PasswordEncoder passwords;
    private final JwtEncoder encoder;
    private final Recovery recovery;
    private final String dummy;

    public Accounts(Database db, Actor actor, PasswordEncoder passwords, JwtEncoder encoder, Recovery recovery) {
        this.db = db;
        this.actor = actor;
        this.passwords = passwords;
        this.encoder = encoder;
        this.recovery = recovery;
        this.dummy = passwords.encode(UUID.randomUUID().toString());
    }

    @Transactional(noRollbackFor = Problem.class)
    public Map<String, String> login(String username, String password) {
        actor.audit(0);
        var row = db.one("""
            select (select id from staff where lower(username)=lower(?) and deleted_at is null
              and status='ACTIVE' and (locked_until is null or locked_until<=now()) for update) id
            """, username);
        Long id = (Long) row.get("id");
        var account = id == null ? Map.of("password_hash", dummy)
            : db.one("select password_hash,role from staff where id=?", id);
        if (!passwords.matches(password, (String) account.get("password_hash")) || id == null) {
            db.update("""
                update staff set failures=(failures+1)%5,
                locked_until=case when failures>=4 then now()+interval '10 minutes' end where id=?
                """, id);
            throw new Problem(401, "INVALID_CREDENTIALS");
        }
        actor.audit(id);
        db.change("update staff set failures=0,locked_until=null where id=?", id);
        UUID session = UUID.randomUUID();
        Instant issued = Instant.now();
        Instant expiry = issued.plusSeconds(1800);
        db.change("insert into sessions values(?,?,?)", session, id, java.sql.Timestamp.from(expiry));
        var claims = JwtClaimsSet.builder().issuer("customer-service").subject(id.toString()).id(session.toString())
            .issuedAt(issued).expiresAt(expiry).claim("role", account.get("role")).build();
        var headers = JwsHeader.with(MacAlgorithm.HS256).build();
        return Map.of("token", encoder.encode(JwtEncoderParameters.from(headers, claims)).getTokenValue());
    }

    public void logout() {
        db.change("delete from sessions where id=?", actor.session());
    }

    public void forgot(String email) {
        recovery.send(email);
    }

    public void reset(String token, String password) {
        recovery.consume(token, passwords.encode(password));
    }

    public long createUser(String username, String email, String role, String password) {
        actor.require(ADMIN, MANAGER);
        return insert(username, email, role, password, ADMIN.equals(actor.role()) ? "ACTIVE" : "PENDING");
    }

    public long customer(String username, String email, String password) {
        actor.audit(0);
        return insert(username, email, "CUSTOMER", password, "ACTIVE");
    }

    private long insert(String username, String email, String role, String password, String status) {
        return db.number("""
            insert into staff(username,email,password_hash,role,status) values(?,?,?,?,?) returning id
            """, username, email, passwords.encode(password), role, status);
    }

    public void approve(long id) {
        actor.require(ADMIN);
        db.change("update staff set status='ACTIVE' where id=? and status='PENDING' and deleted_at is null", id);
    }

    public void editUser(long id, String username, String email, String role, String status) {
        actor.require(ADMIN);
        boolean removeAssignments = !"CASHIER".equals(role) || !"ACTIVE".equals(status);
        if (removeAssignments) ensureNoOpenWork(id);
        db.change("""
            update staff set username=?,email=?,role=?,status=? where id=? and role in ('CASHIER','MANAGER')
            and status<>'PENDING' and deleted_at is null
            """, username, email, role, status, id);
        revoke(id, removeAssignments);
    }

    public void deleteUser(long id) {
        actor.require(ADMIN);
        ensureNoOpenWork(id);
        db.change("update staff set deleted_at=now() where id=? and role in ('CASHIER','MANAGER') and deleted_at is null", id);
        revoke(id, true);
    }

    private void ensureNoOpenWork(long id) {
        db.one("select id from staff where id=? and deleted_at is null for update", id);
        Problem.require(!db.exists("""
            select exists(select 1 from tickets where cashier_id=? and deleted_at is null
            and status in ('WAITING','IN_PROGRESS'))
            """, id), "CONFLICT");
    }

    private void revoke(long id, boolean removeAssignments) {
        db.update("delete from sessions where user_id=?", id);
        db.update("delete from password_reset where user_id=?", id);
        if (removeAssignments) db.update("delete from assignments where cashier_id=?", id);
    }

    @Transactional(readOnly = true)
    public Page<Map<String, Object>> users(Search query) {
        actor.require(ADMIN, MANAGER);
        return db.page(query, """
            select id,username,email,role,
            totals.waiting,totals."inProgress",totals.completed,status from staff where role in ('CASHIER','MANAGER')
            and deleted_at is null and username ilike ? escape '!'
            and (? or (status='PENDING' and created_by=?))
            """, query.pattern(), ADMIN.equals(actor.role()), actor.id());
    }

    @Transactional(readOnly = true)
    public Page<Map<String, Object>> cashiers(Search query) {
        actor.require(MANAGER);
        return db.page(query, """
            select id,username from staff where role='CASHIER' and status='ACTIVE'
            and deleted_at is null and username ilike ? escape '!'
            """, query.pattern());
    }

    @Transactional(readOnly = true)
    public Page<Map<String, Object>> menu(Search query) {
        return db.page(query, "select path from menu where role=?", actor.role());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> profile() {
        return db.one("""
            select id,username,email,role,
            totals.waiting,totals."inProgress",totals.completed,
            (select count(*) from tickets t where completed_at>=date_trunc('day',now(),'America/Guayaquil')
                and (u.role='ADMIN' or t.manager_id=u.id or t.cashier_id=u.id)) attended,
            (select count(*) from staff where status='PENDING' and deleted_at is null
                and (u.role='ADMIN' or created_by=u.id)) pending
            from staff u cross join lateral (
                select count(*) filter(where status='WAITING') waiting,
                    count(*) filter(where status='IN_PROGRESS') "inProgress",
                    count(*) filter(where status='COMPLETED') completed
                from tickets where customer_id=(select id from customers where user_id=u.id)
                and deleted_at is null
            ) totals where u.id=?
            """, actor.id());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> dashboard(LocalDate from, LocalDate to) {
        actor.require(ADMIN);
        if (from != null && to != null && from.isAfter(to)) throw new Problem(400, "INVALID_RANGE");
        return db.one("""
            with work as (select * from tickets where deleted_at is null
                and completed_at>=coalesce(?::date,'-infinity')::timestamp at time zone 'America/Guayaquil'
                and completed_at<coalesce(?::date+1,'infinity')::timestamp at time zone 'America/Guayaquil'),
            accounts as (select status,exists(select from sessions where user_id=u.id and expires_at>now()) online
                from staff u where deleted_at is null)
            select count(*) filter(where online) active, count(*) filter(where not online) inactive,
                count(*) filter(where status='BLOCKED') blocked,
                (select count(distinct register_id) from work) registers,
                (select count(distinct cashier_id) from work) cashiers,
                (select count(distinct manager_id) from work) managers,
                (select count(*) from work) attended from accounts
            """, from, to);
    }
}
