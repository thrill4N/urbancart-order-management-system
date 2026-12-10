package com.urbancart.api.param;

import java.util.List;

public record MultiSelectParam(
        String key,
        String label,
        boolean required,
        List<String> options) implements ParamSpec {
    public MultiSelectParam {
        options = List.copyOf(options);
    }

    @Override
    public String type() {
        return "multi-select";
    }
}