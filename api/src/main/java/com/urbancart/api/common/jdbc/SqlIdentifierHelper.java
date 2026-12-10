package com.urbancart.api.common.jdbc;

import java.util.regex.Pattern;

public final class SqlIdentifierHelper {
    private static final Pattern SAFE_IDENTIFIER = Pattern.compile("[a-z][a-z0-9_]*");

    private SqlIdentifierHelper() {
    }

    public static String quote(String identifier) {
        if (identifier == null || !SAFE_IDENTIFIER.matcher(identifier).matches()) {
            throw new IllegalArgumentException("Invalid SQL identifier");
        }
        return "\"" + identifier + "\"";
    }
}