package com.urbancart.api.param;

public record DateParam(String key, String label, boolean required) implements ParamSpec {
    @Override
    public String type() {
        return "date";
    }
}