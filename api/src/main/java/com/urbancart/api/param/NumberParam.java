package com.urbancart.api.param;

import java.math.BigDecimal;

public record NumberParam(
        String key,
        String label,
        boolean required,
        BigDecimal minimum,
        BigDecimal maximum) implements ParamSpec {
    @Override
    public String type() {
        return "number";
    }
}