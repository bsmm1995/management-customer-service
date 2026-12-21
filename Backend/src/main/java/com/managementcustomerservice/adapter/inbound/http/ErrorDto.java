package com.managementcustomerservice.adapter.inbound.http;

public record ErrorDto(int status, String code, String message, String requestId) {
}
