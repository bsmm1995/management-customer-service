package com.managementcustomerservice.shared.application;

public record Search(int page, int size, String text) {
    public Search {
        if (size < 1 || size > 100 || page < 0 || page > 1000000) throw new IllegalArgumentException();
        text = text == null ? "" : text.strip().replaceAll("\\s+", " ");
    }

    public String pattern() {
        return "%" + text.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }

    public int offset() {
        return page * size;
    }
}
