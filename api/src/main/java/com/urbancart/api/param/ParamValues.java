package com.urbancart.api.param;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public record ParamValues(Map<String, Object> values) {
    public ParamValues {
        values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
    }

    public Object get(String key) {
        return values.get(key);
    }
}