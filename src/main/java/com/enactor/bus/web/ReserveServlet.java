package com.enactor.bus.web;

import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import java.util.UUID;

import com.enactor.bus.model.BusRoute;
import com.enactor.bus.store.DataStore;
import com.enactor.bus.util.JsonUtil;
import com.enactor.bus.util.RouteValidator;

/**
 * Servlet that handles seat reservation requests for bus routes in both forward and reverse directions.
 * 
 * Expects a JSON payload in the POST request body with the following fields:
 * <ul>
 *   <li><b>from</b>: Starting location (String)</li>
 *   <li><b>to</b>: Destination location (String)</li>
 *   <li><b>count</b>: Number of seats to reserve (int, optional, defaults to 1)</li>
 * </ul>
 * 
 * Validates the route and seat availability, then attempts to reserve the requested number of seats.
 * If successful, responds with a JSON object containing reservation details including reserved seats and pricing.
 * If not enough seats are available, responds with HTTP 400 and an error message.
 *
 * @see com.enactor.bus.web.RouteValidator
 * @see com.enactor.bus.web.DataStore
 * @see com.enactor.bus.web.BusRoute
 * @see com.enactor.bus.web.JsonUtil
 */
public class ReserveServlet extends HttpServlet {
    /**
     * Handles POST requests to reserve seats on a bus route.
     * 
     * Expects a JSON body with 'from', 'to', and optional 'count' fields.
     * Validates the route and seat availability, then reserves seats if possible.
     * Responds with reservation details or an error message if seats are insufficient.
     *
     * @param req  the HTTP request containing reservation details in JSON format
     * @param resp the HTTP response returning reservation result or error
     * @throws IOException if an I/O error occurs while processing the request
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        @SuppressWarnings("unchecked")
        Map<String, Object> request = (Map<String, Object>) JsonUtil.fromJson(req.getReader().lines()
                .reduce("", (a, b) -> a + b), Map.class);

        String from = (String) request.get("from");
        String to = (String) request.get("to");
        int count = ((Number) request.getOrDefault("count", request.getOrDefault("passengers", 1))).intValue();
        Number priceConfirmationNum = (Number) request.get("priceConfirmation");

        BusRoute route = DataStore.getRoute();
        if (!RouteValidator.validate(resp, route, from, to, count))
            return;

        double pricePerSeat = route.getPrice(from, to);
        double totalPrice = pricePerSeat * count;

        if (priceConfirmationNum != null) {
            double priceConfirmation = priceConfirmationNum.doubleValue();
            if (Double.compare(priceConfirmation, totalPrice) != 0) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.setContentType("application/json");
                resp.getWriter().write(JsonUtil.toJson(Map.of("error", "Price confirmation mismatch")));
                return;
            }
        }

        List<String> seats = route.reserve(from, to, count);
        resp.setContentType("application/json");
        if (seats.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write(JsonUtil.toJson(Map.of("error", "Not enough seats")));
        } else {
            String reservationId = UUID.randomUUID().toString();
            resp.getWriter().write(JsonUtil.toJson(Map.of(
                    "reservationId", reservationId,
                    "from", from,
                    "to", to,
                    "passengers", count,
                    "seats", seats,
                    "pricePerSeat", pricePerSeat,
                    "total", totalPrice)));
        }
    }
}