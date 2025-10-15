package com.enactor.bus.util;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.enactor.bus.model.BusRoute;

/**
 * Provides utility methods to validate bus route booking inputs.
 * This class ensures that the origin and destination stops are valid,
 * distinct, and exist within the specified bus route. It also validates
 * the requested seat count against predefined constraints.
 * <br>
 * Validation applies to both forward and reverse journeys on the bus route.
 */
public class RouteValidator {

    /**
     * Validates the booking request parameters for a given bus route.
     * <br>
     * The validation performed includes:
     * <ul>
     *   <li>Checking that both 'from' and 'to' stop names are non-null and non-blank.</li>
     *   <li>Verifying that both stops exist within the provided {@link BusRoute}.</li>
     *   <li>Ensuring the origin and destination stops are not identical.</li>
     *   <li>Confirming the seat count is a positive integer and does not exceed the maximum allowed (40).</li>
     * </ul>
     * If any validation fails, an error message is sent in the HTTP response with status 400 (Bad Request).
     *
     * @param resp  the {@link HttpServletResponse} used to send error responses if validation fails
     * @param route the {@link BusRoute} containing the list of valid stops
     * @param from  the name of the origin stop; must be non-null and non-blank
     * @param to    the name of the destination stop; must be non-null and non-blank
     * @param count the number of seats requested; must be between 1 and 40 inclusive
     * @return {@code true} if all validations pass and the booking request is valid; {@code false} otherwise
     * @throws IOException if an I/O error occurs while writing the error response
     */
    public static boolean validate(HttpServletResponse resp, BusRoute route,
                                   String from, String to, int count) throws IOException {

        List<String> stops = route.getStops();

        // Basic null / blank check
        if (from == null || to == null || from.isBlank() || to.isBlank()) {
            respond(resp, "Both 'from' and 'to' are required");
            return false;
        }
        // Validate stops
        if (!stops.contains(from) || !stops.contains(to)) {
            respond(resp, "Invalid stop name");
            return false;
        }
        // Same stop check
        if (from.equals(to)) {
            respond(resp, "Origin and destination cannot be the same");
            return false;
        }
        
        // Seat count check
        if (count <= 0) {
            respond(resp, "Seat count must be greater than 0");
            return false;
        }
        if (count > 40) {
            respond(resp, "Seat count exceeds total available seats");
            return false;
        }

        resp.setStatus(HttpServletResponse.SC_OK);
        return true;
    }

    /**
     * Sends a JSON-formatted error response with HTTP 400 (Bad Request) status.
     *
     * @param resp    the HttpServletResponse to which the error message will be written
     * @param message the error message to include in the response body
     * @throws IOException if an input or output exception occurs while writing the response
     */
    private static void respond(HttpServletResponse resp, String message) throws IOException {
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        resp.setContentType("application/json");
        resp.getWriter().write(JsonUtil.toJson(Map.of("error", message)));
    }
}