package com.urbancart.api.browser;

public record FilterSpec(String column, FilterOperator operator, String value) {
}