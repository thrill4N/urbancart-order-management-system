package com.urbancart.api.param;

public record TextParam(
        String key,
        String label,
        boolean required,
        int minLength,
        int maxLength) implements ParamSpec {
    @Override
    public String type() {
        return "text";
    }
}