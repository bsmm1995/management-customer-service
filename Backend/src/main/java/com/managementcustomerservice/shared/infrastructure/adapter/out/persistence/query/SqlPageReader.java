package com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query;

import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Runs read models that join several modules or aggregate rows. Statements are constants and values are always bound.
 */
@Component
@RequiredArgsConstructor
public class SqlPageReader {
    private final JdbcClient jdbc;

    public <T> PageResult<T> read(Class<T> type, PageQuery query, String statement, String order, Map<String, ?> values) {
        long total = jdbc.sql("select count(*) from (" + statement + ") results").params(values)
            .query(Long.class).single();
        var rows = jdbc.sql(statement + " order by " + order + " limit :limit offset :offset").params(values)
            .param("limit", query.size()).param("offset", query.offset())
            .query(new DataClassRowMapper<>(type)).list();
        return new PageResult<>(rows, query.page(), query.size(), total);
    }
}
