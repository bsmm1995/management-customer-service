package com.managementcustomerservice.identity.infrastructure.adapter.in.rest.controller;

import com.managementcustomerservice.generated.api.AuthenticationApi;
import com.managementcustomerservice.generated.model.AccessTokenDto;
import com.managementcustomerservice.generated.model.AccessTokenResponseDto;
import com.managementcustomerservice.generated.model.LoginRequestDto;
import com.managementcustomerservice.generated.model.PasswordResetConfirmationDto;
import com.managementcustomerservice.generated.model.PasswordResetRequestDto;
import com.managementcustomerservice.identity.application.port.in.AuthenticationUseCase;
import com.managementcustomerservice.identity.application.port.in.PasswordRecoveryUseCase;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.response.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class AuthenticationController implements AuthenticationApi {
    private final AuthenticationUseCase authentication;
    private final PasswordRecoveryUseCase recovery;
    private final ApiResponses responses;

    @Override
    public ResponseEntity<AccessTokenResponseDto> login(LoginRequestDto request) {
        var issued = authentication.login(request.getUsername(), request.getPassword());
        return ResponseEntity.ok(new AccessTokenResponseDto(responses.metadata(), new AccessTokenDto(issued.token())));
    }

    @Override
    public ResponseEntity<Void> logout() {
        authentication.logout();
        return responses.noContent();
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
}
