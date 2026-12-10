package com.urbancart.api.report;

import com.urbancart.api.common.dto.QueryResult;
import com.urbancart.api.common.jdbc.AbstractJdbcRepository;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public class ReportQueryRepository extends AbstractJdbcRepository {
    public ReportQueryRepository(NamedParameterJdbcTemplate jdbc) {
        super(jdbc);
    }

    @Transactional(readOnly = true)
    public QueryResult execute(Report report) {
        return execute(report, Map.of());
    }

    @Transactional(readOnly = true)
    public QueryResult execute(Report report, Map<String, Object> parameters) {
        return query(report.sql() + "\nLIMIT :rowLimit", parameters);
    }
}