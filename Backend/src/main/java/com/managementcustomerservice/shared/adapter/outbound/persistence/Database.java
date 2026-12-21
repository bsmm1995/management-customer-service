package com.managementcustomerservice.shared.adapter.outbound.persistence;

import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Problem;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class Database {
    private final JdbcTemplate jdbc;

    public Map<String, Object> one(String sql, Object... args) {
        return find(sql, args).orElseThrow(Problem::missing);
    }

    public Optional<Map<String, Object>> find(String sql, Object... args) {
        return jdbc.queryForList(sql, args).stream().findFirst();
    }

    public long number(String sql, Object... args) {
        return jdbc.queryForObject(sql, Long.class, args);
    }

    public boolean exists(String sql, Object... args) {
        return Boolean.TRUE.equals(jdbc.queryForObject(sql, Boolean.class, args));
    }

    public int update(String sql, Object... args) {
        return jdbc.update(sql, args);
    }

    public void change(String sql, Object... args) {
        if (update(sql, args) != 1) throw Problem.missing();
    }

    public <T> List<T> list(Class<T> type, String sql, Object... args) {
        return jdbc.query(sql, new DataClassRowMapper<>(type), args);
    }

    public <T> Page<T> page(Class<T> type, Search query, String order, String statement, Object... values) {
        long count = number("select count(*) from (" + statement + ") results", values);
        var params = new ArrayList<>(Arrays.asList(values));
        params.add(query.size());
        params.add(query.offset());
        var rows = list(type, statement + " order by " + order + " limit ? offset ?", params.toArray());
        return new Page<>(rows, query.page(), query.size(), count);
    }
}
