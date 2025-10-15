package com.enactor.bus.web;

import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

import com.enactor.bus.store.DataStore;
import com.enactor.bus.util.JsonUtil;

/**
 * Servlet that handles POST requests to reset the current route data in the application.
 *
 * When a POST request is received, this servlet invokes the {@code reset()} method on the
 * application's route data store, effectively resetting the route information.
 * It then responds with a JSON message indicating the reset was successful.
 *
 * Example response:
 * <pre>
 * {
 *   "status": "reset successful"
 * }
 * </pre>
 *
 * @see DataStore#getRoute()
 * @see com.enactor.bus.web.util.JsonUtil
 */
public class ResetServlet extends HttpServlet {
    /**
     * Handles HTTP POST requests to reset the route data in the application.
     * Invokes the reset operation on the route data store and responds with a JSON
     * message indicating the reset was successful.
     *
     * @param req  the HttpServletRequest object that contains the request the client made to the servlet
     * @param resp the HttpServletResponse object that contains the response the servlet returns to the client
     * @throws IOException if an input or output error occurs while handling the request
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        DataStore.getRoute().reset();
        resp.setContentType("application/json");
        resp.getWriter().write(JsonUtil.toJson(Map.of("status", "reset successful")));
    }
}