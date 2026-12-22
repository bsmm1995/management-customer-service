package com.managementcustomerservice.identity.infrastructure.adapter.in.rest.cookie;

import com.managementcustomerservice.generated.api.AuthenticationApi;
import com.managementcustomerservice.identity.application.dto.view.OpenedSession;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import java.net.URI;
import java.time.Duration;
import java.util.Optional;

/**
 * Carries the secret of a session. Scripts cannot read it, other sites cannot send it, and the browser attaches it only
 * to the operation that restores the session.
 */
@Component
public class SessionCookie {
    private static final String NAME = "session";
    private static final String SAME_SITE = "Strict";
    private static final String HTTPS = "https";
    private final boolean secure;

    SessionCookie(@Value("${app.identity.public-url}") URI publicUrl) {
        secure = HTTPS.equalsIgnoreCase(publicUrl.getScheme());
    }

    public String issue(OpenedSession session) {
        return build(session.secret(), session.lifetime());
    }

    public String expire() {
        return build("", Duration.ZERO);
    }

    public Optional<String> read(HttpServletRequest request) {
        return Optional.ofNullable(WebUtils.getCookie(request, NAME)).map(Cookie::getValue);
    }

    private String build(String value, Duration lifetime) {
        return ResponseCookie.from(NAME, value).httpOnly(true).secure(secure).sameSite(SAME_SITE)
            .path(AuthenticationApi.PATH_RESTORE_SESSION).maxAge(lifetime).build().toString();
    }
}
