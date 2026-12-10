package com.urbancart.api.param;

public record DateRangeParam(
        String key,
        String label,
        boolean required,
        String fromKey,
        String toKey) implements ParamSpec {
    @Override
    public String type() {
        return "date-range";
    }
}