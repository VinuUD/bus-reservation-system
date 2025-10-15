package com.enactor.bus.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

import com.enactor.bus.util.JsonUtil;

/**
 * A simple health-check endpoint for the Bus Reservation application.
 * This servlet responds to GET requests with a JSON object indicating the service status.
 */
public class HealthServlet extends HttpServlet {

    /**
     * Handles GET requests by returning a JSON response that indicates the health status of the service.
     * The response contains the service status and the name of the application.
     *
     * @param req  the HttpServletRequest object that contains the request the client made to the servlet
     * @param resp the HttpServletResponse object that contains the response the servlet returns to the client
     * @throws ServletException if an input or output error occurs while the servlet is handling the GET request
     * @throws IOException      if the request for the GET could not be handled
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setStatus(HttpServletResponse.SC_OK);

        String json = JsonUtil.toJson(Map.of(
                "status", "OK",
                "service", "bus-reservation"
        ));
        resp.getWriter().write(json);
    }
}