package com.urbancart.api.browser;

import java.util.Locale;

public enum FilterOperator {
    EQ,
    CONTAINS,
    GT,
    GTE,
    LT,
    LTE,
    IN;

    public static FilterOperator parse(String value) {
        try {
            return valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unsupported filter operator");
        }
    }
}