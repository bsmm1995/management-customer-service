package com.managementcustomerservice.shared.domain;

public final class Problem extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final String code;
    private final int status;

    public Problem(int status, String code) {
        super(code);
        this.code = code;
        this.status = status;
    }

    public String code() {
        return code;
    }

    public int status() {
        return status;
    }

    public static void require(boolean condition, String code) {
        if (!condition) throw new Problem(409, code);
    }

    public static Problem missing() {
        return new Problem(404, "RESOURCE_NOT_FOUND");
    }
}
