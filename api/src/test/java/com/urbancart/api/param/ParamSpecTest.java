package com.urbancart.api.param;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ParamSpecTest {
    @Test
    void selectOptionsAreImmutableAndExposeUiType() {
        List<String> options = new ArrayList<>(List.of("Open", "Closed"));
        SelectParam parameter = new SelectParam("status", "Status", false, options);
        options.add("Injected");

        assertEquals(List.of("Open", "Closed"), parameter.options());
        assertEquals("select", parameter.type());
    }
}