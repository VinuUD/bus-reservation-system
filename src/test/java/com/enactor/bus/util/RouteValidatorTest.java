package com.enactor.bus.util;

import com.enactor.bus.model.BusRoute;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

class MockResponse extends HttpServletResponseWrapper {
    private int status;

    MockResponse(HttpServletResponse response) {
        super(response);
    }

    @Override
    public void setStatus(int sc) {
        status = sc;
    }

    public int getStatus() {
        return status;
    }
}

public class RouteValidatorTest {

    private BusRoute route;

    @BeforeEach
    void setup() {
        route = new BusRoute();
    }

    private MockResponse createMockResponse() throws IOException {
        HttpServletResponse mockResponse = Mockito.mock(HttpServletResponse.class);
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        Mockito.when(mockResponse.getWriter()).thenReturn(printWriter);
        return new MockResponse(mockResponse);
    }

    @Test
    void testInvalidStopName() throws IOException {
        MockResponse resp = createMockResponse();
        boolean result = RouteValidator.validate(resp, route, "X", "Y", 1);
        assertFalse(result);
        assertEquals(400, resp.getStatus());
    }

    @Test
    void testSameStop() throws IOException {
        MockResponse resp = createMockResponse();
        boolean result = RouteValidator.validate(resp, route, "A", "A", 1);
        assertFalse(result);
        assertEquals(400, resp.getStatus());
    }

    @Test
    void testValidForwardRoute() throws IOException {
        MockResponse resp = createMockResponse();
        boolean result = RouteValidator.validate(resp, route, "A", "C", 2);
        assertTrue(result);
        assertEquals(200, resp.getStatus());
    }

    @Test
    void testValidReverseRoute() throws IOException {
        MockResponse resp = createMockResponse();
        boolean result = RouteValidator.validate(resp, route, "D", "B", 1);
        assertTrue(result);
        assertEquals(200, resp.getStatus());
    }

    @Test
    void testInvalidPassengerCountZero() throws IOException {
        MockResponse resp = createMockResponse();
        boolean result = RouteValidator.validate(resp, route, "A", "B", 0);
        assertFalse(result);
        assertEquals(400, resp.getStatus());
    }

    @Test
    void testInvalidPassengerCountNegative() throws IOException {
        MockResponse resp = createMockResponse();
        boolean result = RouteValidator.validate(resp, route, "A", "B", -5);
        assertFalse(result);
        assertEquals(400, resp.getStatus());
    }

    @Test
    void testPassengerCountExceedsTotalSeats() throws IOException {
        MockResponse resp = createMockResponse();
        boolean result = RouteValidator.validate(resp, route, "A", "B", 41);
        assertFalse(result);
        assertEquals(400, resp.getStatus());
    }

    @Test
    void testValidForwardRouteWithMaxSeats() throws IOException {
        MockResponse resp = createMockResponse();
        boolean result = RouteValidator.validate(resp, route, "A", "D", 40);
        assertTrue(result);
        assertEquals(200, resp.getStatus());
    }

    @Test
    void testValidReverseRouteWithMaxSeats() throws IOException {
        MockResponse resp = createMockResponse();
        boolean result = RouteValidator.validate(resp, route, "D", "A", 40);
        assertTrue(result);
        assertEquals(200, resp.getStatus());
    }
}