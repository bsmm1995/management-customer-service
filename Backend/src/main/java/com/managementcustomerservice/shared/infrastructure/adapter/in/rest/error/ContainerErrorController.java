package com.managementcustomerservice.shared.infrastructure.adapter.in.rest.error;

import com.managementcustomerservice.generated.model.ProblemResponseDto;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Answers the failures that the container forwards because no filter or controller handled them.
 */
@RestController
@RequiredArgsConstructor
class ContainerErrorController implements ErrorController {
    private static final String PATH = "${server.error.path:/error}";
    private final ProblemFactory problems;

    @RequestMapping(PATH)
    ResponseEntity<ProblemResponseDto> handle(HttpServletRequest request) {
        var status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) instanceof Integer code
            ? HttpStatusCode.valueOf(code) : HttpStatus.NOT_FOUND;
        var path = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI) instanceof String uri
            ? uri : request.getRequestURI();
        var body = problems.create(path, status);
        return ResponseEntity.status(body.getError().getStatus()).contentType(MediaType.APPLICATION_JSON).body(body);
    }
}
