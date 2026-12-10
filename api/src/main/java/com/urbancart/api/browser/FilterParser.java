package com.urbancart.api.browser;

import com.urbancart.api.common.exception.InvalidParameterException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class FilterParser {
    private static final int MAX_FILTERS = 20;
    private static final int MAX_FILTER_LENGTH = 512;

    public List<FilterSpec> parse(List<String> encodedFilters) {
        if (encodedFilters.size() > MAX_FILTERS) {
            throw new InvalidParameterException("At most " + MAX_FILTERS + " filters are allowed.");
        }
        List<FilterSpec> filters = new ArrayList<>();
        for (String encoded : encodedFilters) {
            if (encoded.length() > MAX_FILTER_LENGTH) {
                throw new InvalidParameterException("A filter exceeds the maximum length.");
            }
            String[] parts = encoded.split(":", 3);
            if (parts.length != 3 || parts[0].isBlank() || parts[2].isBlank()) {
                throw new InvalidParameterException("Filters must use column:operator:value format.");
            }
            FilterOperator operator;
            try {
                operator = FilterOperator.parse(parts[1]);
            } catch (IllegalArgumentException exception) {
                throw new InvalidParameterException(exception.getMessage());
            }
            filters.add(new FilterSpec(parts[0], operator, parts[2]));
        }
        return List.copyOf(filters);
    }
}