package com.managementcustomerservice.identity.adapter.inbound.http;

import com.managementcustomerservice.identity.application.Accounts;
import com.managementcustomerservice.identity.application.Recovery;
import com.managementcustomerservice.identity.domain.AccountStatus;
import com.managementcustomerservice.shared.application.DateRange;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Role;
import contract.api.IdentityApi;
import contract.model.EditUser;
import contract.model.Forgot;
import contract.model.Login;
import contract.model.NewUser;
import contract.model.Reset;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

import static com.managementcustomerservice.shared.adapter.inbound.http.Responses.created;
import static com.managementcustomerservice.shared.adapter.inbound.http.Responses.ok;

@RestController
@RequiredArgsConstructor
public class IdentityController implements IdentityApi {
    private final Accounts service;
    private final Recovery recovery;

    @Override
    public ResponseEntity<?> login(Login body) {
        return ok(service.login(body.getUsername(), body.getPassword()));
    }

    @Override
    public ResponseEntity<?> forgot(Forgot body) {
        recovery.request(body.getEmail());
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> reset(Reset body) {
        recovery.reset(body.getToken(), body.getPassword());
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> logout() {
        service.logout();
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> profile() {
        return ok(service.profile());
    }

    @Override
    public ResponseEntity<?> menu(Integer page, Integer size) {
        return ok(service.menu(new Search(page, size, null)));
    }

    @Override
    public ResponseEntity<?> cashiers(Integer page, Integer size, String search) {
        return ok(service.cashiers(new Search(page, size, search)));
    }

    @Override
    public ResponseEntity<?> users(Integer page, Integer size, String search) {
        return ok(service.users(new Search(page, size, search)));
    }

    @Override
    public ResponseEntity<?> createUser(NewUser body) {
        return created(service.createUser(body.getUsername(), body.getEmail(), Role.valueOf(body.getRole().name()), body.getPassword()));
    }

    @Override
    public ResponseEntity<?> editUser(Long id, EditUser body) {
        service.editUser(id, body.getUsername(), body.getEmail(), Role.valueOf(body.getRole().name()), AccountStatus.valueOf(body.getStatus().name()));
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> approve(Long id) {
        service.approve(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteUser(Long id) {
        service.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> dashboard(LocalDate from, LocalDate to) {
        return ok(service.dashboard(new DateRange(from, to)));
    }
}
