package com.managementcustomerservice.identity.infrastructure.adapter.in.rest.controller;

import com.managementcustomerservice.generated.api.AuthenticationApi;
import com.managementcustomerservice.generated.model.AccessTokenDto;
import com.managementcustomerservice.generated.model.AccessTokenResponseDto;
import com.managementcustomerservice.generated.model.LoginRequestDto;
import com.managementcustomerservice.generated.model.PasswordResetConfirmationDto;
import com.managementcustomerservice.generated.model.PasswordResetRequestDto;
import com.managementcustomerservice.identity.application.dto.view.IssuedToken;
import com.managementcustomerservice.identity.application.port.in.AuthenticationUseCase;
import com.managementcustomerservice.identity.application.port.in.PasswordRecoveryUseCase;
import com.managementcustomerservice.identity.infrastructure.adapter.in.rest.cookie.SessionCookie;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.response.ApiResponses;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class AuthenticationController implements AuthenticationApi {
    private final AuthenticationUseCase authentication;
    private final PasswordRecoveryUseCase recovery;
    private final SessionCookie cookie;
    private final HttpServletRequest httpRequest;
    private final ApiResponses responses;

    @Override
    public ResponseEntity<AccessTokenResponseDto> login(LoginRequestDto request) {
        var session = authentication.login(request.getUsername(), request.getPassword());
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.issue(session)).body(tokenOf(session.token()));
    }

    @Override
    public ResponseEntity<AccessTokenResponseDto> restoreSession() {
        String secret = cookie.read(httpRequest).orElseThrow(() -> new BusinessException(CommonError.UNAUTHORIZED));
        return ResponseEntity.ok(tokenOf(authentication.restore(secret)));
    }

    @Override
    public ResponseEntity<Void> logout() {
        authentication.logout();
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.expire()).build();
    }

    @Override
    public ResponseEntity<Void> requestPasswordReset(PasswordResetRequestDto request) {
        recovery.requestReset(request.getEmail());
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> resetPassword(PasswordResetConfirmationDto request) {
        recovery.reset(request.getToken(), request.getPassword());
        return responses.noContent();
    }

    private AccessTokenResponseDto tokenOf(IssuedToken issued) {
        return new AccessTokenResponseDto(responses.metadata(), new AccessTokenDto(issued.token()));
    }
}
