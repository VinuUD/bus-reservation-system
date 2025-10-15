package com.enactor.bus.web;

import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

import com.enactor.bus.model.BusRoute;
import com.enactor.bus.store.DataStore;
import com.enactor.bus.util.JsonUtil;
import com.enactor.bus.util.RouteValidator;

/**
 * Servlet that handles HTTP GET requests to check available bus seats between two locations,
 * supporting both forward and reverse route queries.
 * 
 * This servlet expects "from" and "to" parameters in the request, validates the route and parameters,
 * and returns a JSON response containing the list of available seats, their count, and the price per seat
 * for the specified route segment.
 * 
 * The response JSON structure is as follows:
 * <pre>
 * {
 *   "from": "origin",
 *   "to": "destination",
 *   "availableSeats": [ "A1", "A2", ... ],
 *   "count": 2,
 *   "pricePerSeat": 100
 * }
 * </pre>
 * 
 * @see HttpServlet
 * @see com.enactor.bus.util.RouteValidator
 * @see com.enactor.bus.store.DataStore
 * @see com.enactor.bus.util.JsonUtil
 */
public class CheckServlet extends HttpServlet {
    /**
     * Handles HTTP GET requests to check available bus seats between two locations.
     * 
     * This method expects "from" and "to" parameters in the request, validates the route and parameters,
     * then responds with a JSON object containing:
     * <ul>
     *   <li>from: the departure location</li>
     *   <li>to: the destination location</li>
     *   <li>availableSeats: a list of available seat identifiers</li>
     *   <li>count: the number of available seats</li>
     *   <li>pricePerSeat: the price for a seat between the two locations</li>
     * </ul>
     * It supports checking availability for both forward and reverse routes. If validation fails, the response is terminated early.
     *
     * @param req  the {@link HttpServletRequest} containing client request data
     * @param resp the {@link HttpServletResponse} used to send the response
     * @throws IOException if an input or output error occurs while handling the request
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String from = req.getParameter("from");
        String to = req.getParameter("to");
        String passengersParam = req.getParameter("passengers");
        int passengers = 1;
        if (passengersParam != null) {
            try {
                passengers = Integer.parseInt(passengersParam);
            } catch (NumberFormatException e) {
                passengers = 1;
            }
        }

        BusRoute route = DataStore.getRoute();
        if (!RouteValidator.validate(resp, route, from, to, passengers))
            return;

        resp.setContentType("application/json");

        // --- Main logic ---
        List<String> available = route.getAvailableSeats(from, to);
        double pricePerSeat = route.getPrice(from, to);
        double totalPrice = pricePerSeat * passengers;
        resp.getWriter().write(JsonUtil.toJson(Map.of(
                "from", from,
                "to", to,
                "availableSeats", available,
                "count", available.size(),
                "pricePerSeat", pricePerSeat,
                "passengers", passengers,   
                "totalPrice", totalPrice
        )));
    }
}