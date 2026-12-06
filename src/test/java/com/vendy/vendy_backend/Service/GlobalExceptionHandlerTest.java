package com.vendy.vendy_backend.Service;

import com.vendy.vendy_backend.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private Object getField(Object body, String key) {
        Map map = (Map) body;
        return map.get(key);
    }

    @Test
    void handleIllegalArgument_returnsBadRequestWithErrorDetails() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid input value");

        var response = handler.handleIllegalArgument(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, getField(response.getBody(), "status"));
        assertEquals("Bad Request", getField(response.getBody(), "error"));
        assertEquals("Invalid input value", getField(response.getBody(), "message"));
    }

    @Test
    void handleResponseStatus_preservesStatusCodeAndReason() {
        ResponseStatusException ex = new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
        );

        var response = handler.handleResponseStatus(ex);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(401, getField(response.getBody(), "status"));
        assertEquals("Unauthorized", getField(response.getBody(), "error"));
        assertEquals("Invalid email or password", getField(response.getBody(), "message"));
    }
}