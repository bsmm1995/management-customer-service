package com.managementcustomerservice.shared.adapter;

import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Problem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
public class Database {
    private final JdbcTemplate jdbc;

    public Database(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Map<String, Object> one(String sql, Object... args) {
        return jdbc.queryForList(sql, args).stream().findFirst().orElseThrow(Problem::missing);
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

    public Page<Map<String, Object>> page(Search query, String statement, Object... values) {
        long count = number("select count(*) from (" + statement + ") results", values);
        var params = new ArrayList<>(Arrays.asList(values));
        params.add(query.size());
        params.add(query.offset());
        List<Map<String, Object>> rows = jdbc.queryForList(statement + " order by 1 desc limit ? offset ?", params.toArray());
        return new Page<>(rows, query.page(), query.size(), count);
    }
}
