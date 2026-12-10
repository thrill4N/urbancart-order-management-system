package com.urbancart.api.browser;

import com.urbancart.api.common.dto.ChartSpec;
import com.urbancart.api.common.dto.QueryResult;
import com.urbancart.api.common.dto.ResultMeta;
import com.urbancart.api.common.dto.TabularResult;
import com.urbancart.api.common.exception.InvalidParameterException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class TableBrowserService {
    private static final int DEFAULT_PAGE_SIZE = 25;
    private static final int MAX_PAGE_SIZE = 100;
    private final TableCatalog catalog;
    private final FilterParser filterParser;
    private final SqlWhereBuilder whereBuilder;
    private final TableQueryRepository repository;

    public TableBrowserService(
            TableCatalog catalog,
            FilterParser filterParser,
            SqlWhereBuilder whereBuilder,
            TableQueryRepository repository) {
        this.catalog = catalog;
        this.filterParser = filterParser;
        this.whereBuilder = whereBuilder;
        this.repository = repository;
    }

    public List<TableCatalog.TableDefinition> listTables() {
        return catalog.all();
    }

    public TabularResult query(
            String tableId,
            Integer page,
            Integer size,
            String sort,
            String direction,
            List<String> encodedFilters) {
        TableCatalog.TableDefinition table = catalog.get(tableId);
        int pageNumber = page == null ? 0 : page;
        int pageSize = size == null ? DEFAULT_PAGE_SIZE : size;
        if (pageNumber < 0 || pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new InvalidParameterException("Page must be non-negative and size must be from 1 to 100.");
        }
        long offset = (long) pageNumber * pageSize;
        String sortColumn = sort == null ? table.columns().get(0).key() : sort;
        table.column(sortColumn);
        boolean descending;
        if (direction == null || direction.equalsIgnoreCase("asc")) {
            descending = false;
        } else if (direction.equalsIgnoreCase("desc")) {
            descending = true;
        } else {
            throw new InvalidParameterException("Direction must be 'asc' or 'desc'.");
        }
        var where = whereBuilder.build(table, filterParser.parse(encodedFilters));
        QueryResult result = repository.find(table, sortColumn, descending, where, pageSize, offset);
        return new TabularResult(
                table.id(),
                table.title(),
                "Read-only table page.",
                table.columns(),
                result.rows(),
                new ChartSpec("table", null, null, null),
                new ResultMeta(result.rows().size(), result.truncated(), Instant.now()));
    }
}