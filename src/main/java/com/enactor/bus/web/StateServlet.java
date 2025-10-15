package com.enactor.bus.web;

import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

import com.enactor.bus.model.BusRoute;
import com.enactor.bus.store.DataStore;
import com.enactor.bus.util.JsonUtil;

/**
 * Servlet that handles HTTP GET requests to provide the current state of the bus route.
 * 
 * Responds with a JSON object containing the list of stops and a snapshot of seat allocations.
 * The response is intended to safely reflect the internal state of the {@link BusRoute}.
 *
 * Example response:
 * <pre>
 * {
 *   "stops": [...],
 *   "allocations": {...}
 * }
 * </pre>
 *
 * @see BusRoute
 * @see DataStore#getRoute()
 * @see JsonUtil#toJson(Object)
 */
public class StateServlet extends HttpServlet {
    /**
     * Handles HTTP GET requests to provide the current state of the bus route.
     * Retrieves the list of stops and a snapshot of seat allocations from the data store,
     * constructs a JSON response containing this information, and writes it to the response output.
     *
     * @param req  the HttpServletRequest object that contains the request the client made to the servlet
     * @param resp the HttpServletResponse object that contains the response the servlet returns to the client
     * @throws IOException if an input or output error occurs while the servlet is handling the GET request
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        BusRoute route = DataStore.getRoute();
        // reflect internal state safely
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "This endpoint provides the current in-memory state of the bus route and seat allocations.");
        result.put("stops", route.getStops());
        result.put("totalSeats", route.getTotalSeats());
        result.put("priceTable", route.getPriceTable());
        result.put("forwardAllocations", route.getSeatAllocationsSnapshot(true));
        result.put("reverseAllocations", route.getSeatAllocationsSnapshot(false));
        resp.setContentType("application/json");
        resp.getWriter().write(JsonUtil.toJson(result));
    }
}