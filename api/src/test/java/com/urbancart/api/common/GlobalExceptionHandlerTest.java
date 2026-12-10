package com.urbancart.api.common;

import com.urbancart.api.common.exception.GlobalExceptionHandler;
import com.urbancart.api.common.exception.ReportNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {
    @Test
    void returnsRfc7807ProblemForMissingReport() {
        ProblemDetail problem = new GlobalExceptionHandler()
                .handleReportNotFound(new ReportNotFoundException("missing"));

        assertEquals(HttpStatus.NOT_FOUND.value(), problem.getStatus());
        assertEquals("Report not found: missing", problem.getDetail());
        assertEquals(HttpStatus.NOT_FOUND.getReasonPhrase(), problem.getTitle());
    }

    @Test
    void hidesUnexpectedExceptionDetails() {
        ProblemDetail problem = new GlobalExceptionHandler()
                .handleUnexpected(new IllegalStateException("sensitive database detail"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), problem.getStatus());
        assertEquals("The request could not be completed.", problem.getDetail());
    }
}