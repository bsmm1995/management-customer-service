package com.managementcustomerservice.shared.adapter.outbound.persistence;

import com.managementcustomerservice.shared.application.Search;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Conditions use the alias {@code e}. Values are always bound as parameters.
 */
public record Filter(String condition, Map<String, Object> parameters) {
    public Filter {
        parameters = Map.copyOf(parameters);
    }

    public static Filter active() {
        return new Filter("e.deletedAt is null", Map.of());
    }

    public Filter and(String expression) {
        return new Filter(condition + " and " + expression, parameters);
    }

    public Filter and(String expression, String name, Object value) {
        var bound = new LinkedHashMap<>(parameters);
        bound.put(name, value);
        return new Filter(condition + " and " + expression, bound);
    }

    public Filter matching(String expression, Search query) {
        return and(expression + " ilike :pattern escape '!'", "pattern", query.pattern());
    }
}
