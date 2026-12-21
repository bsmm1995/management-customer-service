package com.managementcustomerservice.identity.application;

import com.managementcustomerservice.identity.application.port.PasswordHasher;
import com.managementcustomerservice.identity.application.port.ResetMailer;
import com.managementcustomerservice.identity.application.port.ResetTokens;
import com.managementcustomerservice.identity.domain.IdentityError;
import com.managementcustomerservice.shared.domain.Problem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecoveryTest {
    private static final String EMAIL = "a@example.org";
    private final ResetTokens tokens = mock(ResetTokens.class);
    private final ResetMailer mailer = mock(ResetMailer.class);
    private final Recovery recovery = new Recovery(tokens, mailer, mock(PasswordHasher.class));

    @Test
    void mailFailureInvalidatesUndeliveredLinkWithoutExposingAccount() {
        when(tokens.store(anyString(), eq(EMAIL))).thenReturn(true);
        assertDoesNotThrow(() -> recovery.request(EMAIL));
        verify(tokens).discard(anyString());
    }

    @Test
    void unknownAddressSendsNothing() {
        recovery.request(EMAIL);
        verifyNoInteractions(mailer);
    }

    @Test
    void usedOrExpiredLinkIsRejected() {
        assertEquals(IdentityError.INVALID_RESET_TOKEN,
            assertThrows(Problem.class, () -> recovery.reset("used", "Sample123")).error());
    }
}
