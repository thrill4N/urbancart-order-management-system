package com.urbancart.api.param;

import java.util.List;

public record RadioParam(
        String key,
        String label,
        boolean required,
        List<String> options) implements ParamSpec {
    public RadioParam {
        options = List.copyOf(options);
    }

    @Override
    public String type() {
        return "radio";
    }
}