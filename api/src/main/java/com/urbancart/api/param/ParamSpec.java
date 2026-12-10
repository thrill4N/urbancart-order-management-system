package com.urbancart.api.param;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public sealed interface ParamSpec permits TextParam, NumberParam, DateParam,
        DateRangeParam, SelectParam, MultiSelectParam, RadioParam {
    String key();

    String label();

    boolean required();

    String type();

    default Map<String, Object> metadata() {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("key", key());
        metadata.put("label", label());
        metadata.put("required", required());
        metadata.put("type", type());
        if (this instanceof TextParam text) {
            metadata.put("minLength", text.minLength());
            metadata.put("maxLength", text.maxLength());
        } else if (this instanceof NumberParam number) {
            metadata.put("minimum", number.minimum());
            metadata.put("maximum", number.maximum());
        } else if (this instanceof DateRangeParam range) {
            metadata.put("fromKey", range.fromKey());
            metadata.put("toKey", range.toKey());
        } else if (this instanceof SelectParam select) {
            metadata.put("options", select.options());
        } else if (this instanceof MultiSelectParam multiSelect) {
            metadata.put("options", multiSelect.options());
        } else if (this instanceof RadioParam radio) {
            metadata.put("options", radio.options());
        }
        return Collections.unmodifiableMap(metadata);
    }
}