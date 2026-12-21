package com.managementcustomerservice.identity.application;

import com.managementcustomerservice.shared.adapter.Database;
import com.managementcustomerservice.shared.domain.Problem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class Recovery {
    private final Database db;
    private final JavaMailSender sender;
    private final String baseUrl;

    public Recovery(Database db, JavaMailSender sender, @Value("${app.public-url}") String baseUrl) {
        this.db = db;
        this.sender = sender;
        this.baseUrl = baseUrl;
    }

    void send(String email) {
        String token = (UUID.randomUUID().toString() + UUID.randomUUID()).replace("-", "");
        int inserted = db.update("""
            insert into password_reset select encode(sha256(convert_to(?,'UTF8')),'hex'),id,now()+interval '15 minutes'
            from staff where lower(email)=lower(?) and deleted_at is null and status='ACTIVE'
            on conflict(user_id) do update set digest=excluded.digest,expires_at=excluded.expires_at
            where password_reset.expires_at<now()+interval '14 minutes'
            """, token, email);
        if (inserted == 0) return;
        var message = new SimpleMailMessage();
        message.setTo(email);
        message.setFrom("support@example.org");
        message.setSubject("Password reset");
        message.setText("This link expires in 15 minutes: " + baseUrl + "/reset#" + token);
        try {
            sender.send(message);
        } catch (MailException unavailable) {
            // Preserve the same public response for known and unknown addresses.
            db.update("delete from password_reset where digest=encode(sha256(convert_to(?,'UTF8')),'hex')", token);
            System.getLogger(Recovery.class.getName()).log(System.Logger.Level.WARNING, "Password reset mail failed");
        }
    }

    void consume(String token, String hash) {
        int updated = db.update("""
            with consumed as (delete from password_reset where digest=encode(sha256(convert_to(?,'UTF8')),'hex')
                and expires_at>now() returning user_id),
            revoked as (delete from sessions where user_id in (select user_id from consumed))
            update staff set password_hash=?,failures=0,locked_until=null
                where id in (select user_id from consumed) and deleted_at is null
            """, token, hash);
        if (updated != 1) throw new Problem(400, "INVALID_RESET_TOKEN");
    }
}
