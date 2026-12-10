package com.urbancart.api.common.exception;

public class TableNotFoundException extends UrbanCartException {
    public TableNotFoundException(String tableId) {
        super("Table not found: " + tableId);
    }
}