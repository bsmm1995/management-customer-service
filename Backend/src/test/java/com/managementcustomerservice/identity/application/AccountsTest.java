package com.managementcustomerservice.identity.application;

import com.managementcustomerservice.shared.adapter.Actor;
import com.managementcustomerservice.shared.adapter.Database;
import com.managementcustomerservice.shared.domain.Problem;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountsTest {
    private final Database db = mock(Database.class);
    private final Actor actor = mock(Actor.class);
    private final JavaMailSender sender = mock(JavaMailSender.class);
    private final Recovery recovery = new Recovery(db, sender, "https://example.org");
    private final Accounts accounts = new Accounts(db, actor, mock(PasswordEncoder.class),
        mock(JwtEncoder.class), recovery);

    @Test
    void editingCashierPreservesAssignments() {
        accounts.editUser(7, "cashier7", "new@example.org", "CASHIER", "ACTIVE");
        verify(actor).require("ADMIN");
        verify(db, never()).update(contains("delete from assignments"), eq(7L));
        verify(db).update(contains("delete from sessions"), eq(7L));
    }

    @Test
    void openWorkPreventsRemovalAndRoleChange() {
        when(db.exists(contains("from tickets"), eq(7L))).thenReturn(true);
        assertEquals(409, assertThrows(Problem.class, () -> accounts.deleteUser(7)).status());
        assertEquals(409, assertThrows(Problem.class, () ->
            accounts.editUser(7, "manager7", "new@example.org", "MANAGER", "ACTIVE")).status());
        verify(db, never()).change(anyString(), any(Object[].class));
    }

    @Test
    void mailFailureInvalidatesUndeliveredLinkWithoutExposingAccount() {
        when(db.update(contains("insert into password_reset"), anyString(), eq("a@example.org"))).thenReturn(1);
        doThrow(new MailSendException("offline")).when(sender).send(any(SimpleMailMessage.class));
        assertDoesNotThrow(() -> accounts.forgot("a@example.org"));
        verify(db).update(contains("delete from password_reset where digest"), anyString());
    }
}
