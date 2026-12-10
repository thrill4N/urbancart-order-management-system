package com.urbancart.api.param;

import java.util.List;

public record SelectParam(
        String key,
        String label,
        boolean required,
        List<String> options) implements ParamSpec {
    public SelectParam {
        options = List.copyOf(options);
    }

    @Override
    public String type() {
        return "select";
    }
}