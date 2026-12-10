package com.urbancart.api.common.exception;

public class ReportNotFoundException extends UrbanCartException {
    public ReportNotFoundException(String reportId) {
        super("Report not found: " + reportId);
    }
}