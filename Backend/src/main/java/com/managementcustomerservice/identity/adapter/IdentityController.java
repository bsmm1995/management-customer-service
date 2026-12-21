package com.managementcustomerservice.identity.adapter;

import com.managementcustomerservice.identity.application.Accounts;
import com.managementcustomerservice.shared.application.Search;
import contract.api.IdentityApi;
import contract.model.EditUser;
import contract.model.Forgot;
import contract.model.Login;
import contract.model.NewUser;
import contract.model.Reset;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import static com.managementcustomerservice.adapter.inbound.http.Responses.created;
import static com.managementcustomerservice.adapter.inbound.http.Responses.ok;

@RestController
public class IdentityController implements IdentityApi {
    private final Accounts service;

    public IdentityController(Accounts service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<?> login(Login body) {
        return ok(service.login(body.getUsername(), body.getPassword()));
    }

    @Override
    public ResponseEntity<?> forgot(Forgot body) {
        service.forgot(body.getEmail());
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> reset(Reset body) {
        service.reset(body.getToken(), body.getPassword());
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
        return created(service.createUser(body.getUsername(), body.getEmail(), body.getRole().name(), body.getPassword()));
    }

    @Override
    public ResponseEntity<?> editUser(Long id, EditUser body) {
        service.editUser(id, body.getUsername(), body.getEmail(), body.getRole().name(), body.getStatus().name());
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
    public ResponseEntity<?> dashboard(java.time.LocalDate from, java.time.LocalDate to) {
        return ok(service.dashboard(from, to));
    }
}
