package com.urbancart.api.param;

import com.urbancart.api.common.exception.InvalidParameterException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class ParamParser {
    public ParamValues parse(List<? extends ParamSpec> specs, Map<String, List<String>> supplied) {
        Set<String> allowedKeys = new HashSet<>();
        Map<String, Object> values = new LinkedHashMap<>();
        for (ParamSpec spec : specs) {
            if (spec instanceof DateRangeParam range) {
                allowedKeys.add(range.fromKey());
                allowedKeys.add(range.toKey());
                parseDateRange(range, supplied, values);
            } else {
                allowedKeys.add(spec.key());
                parseSingle(spec, supplied, values);
            }
        }
        for (String key : supplied.keySet()) {
            if (!allowedKeys.contains(key)) {
                throw invalid(key, "is not supported");
            }
        }
        return new ParamValues(values);
    }

    private void parseSingle(ParamSpec spec, Map<String, List<String>> supplied, Map<String, Object> target) {
        List<String> items = supplied.getOrDefault(spec.key(), List.of());
        if (items.isEmpty()) {
            if (spec.required()) {
                throw invalid(spec.key(), "is required");
            }
            target.put(spec.key(), null);
            return;
        }
        if (!(spec instanceof MultiSelectParam) && items.size() != 1) {
            throw invalid(spec.key(), "must have one value");
        }

        String raw = items.get(0);
        Object value;
        try {
            if (spec instanceof TextParam text) {
                value = parseText(text, raw);
            } else if (spec instanceof NumberParam number) {
                value = parseNumber(number, raw);
            } else if (spec instanceof DateParam) {
                value = LocalDate.parse(raw);
            } else if (spec instanceof SelectParam select) {
                value = parseChoice(select.key(), select.options(), raw);
            } else if (spec instanceof RadioParam radio) {
                value = parseChoice(radio.key(), radio.options(), raw);
            } else if (spec instanceof MultiSelectParam multi) {
                value = parseChoices(multi, items);
            } else {
                throw new IllegalStateException("Date ranges are parsed separately");
            }
        } catch (NumberFormatException | DateTimeParseException exception) {
            throw invalid(spec.key(), "has an invalid value");
        }
        target.put(spec.key(), value);
    }

    private Object parseText(TextParam spec, String raw) {
        if (raw.length() < spec.minLength() || raw.length() > spec.maxLength()) {
            throw invalid(spec.key(), "has an invalid length");
        }
        return raw;
    }

    private BigDecimal parseNumber(NumberParam spec, String raw) {
        BigDecimal value = new BigDecimal(raw);
        if ((spec.minimum() != null && value.compareTo(spec.minimum()) < 0)
                || (spec.maximum() != null && value.compareTo(spec.maximum()) > 0)) {
            throw invalid(spec.key(), "is outside the allowed range");
        }
        return value;
    }

    private String parseChoice(String key, List<String> options, String value) {
        if (!options.contains(value)) {
            throw invalid(key, "is not an allowed option");
        }
        return value;
    }

    private List<String> parseChoices(MultiSelectParam spec, List<String> values) {
        List<String> parsed = new ArrayList<>();
        for (String value : values) {
            parsed.add(parseChoice(spec.key(), spec.options(), value));
        }
        return List.copyOf(parsed);
    }

    private void parseDateRange(
            DateRangeParam spec,
            Map<String, List<String>> supplied,
            Map<String, Object> target) {
        List<String> fromValues = supplied.getOrDefault(spec.fromKey(), List.of());
        List<String> toValues = supplied.getOrDefault(spec.toKey(), List.of());
        if (fromValues.size() > 1 || toValues.size() > 1
                || spec.required() && (fromValues.isEmpty() || toValues.isEmpty())
                || fromValues.isEmpty() != toValues.isEmpty()) {
            throw invalid(spec.key(), "requires one start and end date");
        }
        if (fromValues.isEmpty() && toValues.isEmpty()) {
            target.put(spec.fromKey(), null);
            target.put(spec.toKey(), null);
            return;
        }
        try {
            LocalDate from = LocalDate.parse(fromValues.get(0));
            LocalDate to = LocalDate.parse(toValues.get(0));
            if (from.isAfter(to)) {
                throw invalid(spec.key(), "has a start date after its end date");
            }
            target.put(spec.fromKey(), from);
            target.put(spec.toKey(), to);
        } catch (DateTimeParseException exception) {
            throw invalid(spec.key(), "has an invalid date");
        }
    }

    private InvalidParameterException invalid(String key, String reason) {
        return new InvalidParameterException("Parameter '" + key + "' " + reason + ".");
    }
}