package com.enactor.bus.model;

import java.util.*;

/**
 * Represents a bus route with a fixed set of stops and seats.
 * 
 * This class manages seat allocations for different segments of the route,
 * supports seat reservation, and provides pricing information for each segment.
 * 
 * <ul>
 * <li>Stops: A fixed list of stops (e.g., "A", "B", "C", "D").</li>
 * <li>Seats: 40 seats, each identified by a unique seat ID (e.g., "1A").</li>
 * <li>Allocations: Tracks seat allocations for both forward and reverse
 * directions.</li>
 * <li>Pricing: Provides segment-based pricing.</li>
 * </ul>
 * 
 * Main features:
 * <ul>
 * <li>Check available seats for a segment.</li>
 * <li>Reserve seats for a segment.</li>
 * <li>Get pricing for a segment.</li>
 * <li>Reset all seat allocations.</li>
 * </ul>
 * 
 * Example usage:
 * 
 * <pre>
 * BusRoute route = new BusRoute();
 * List&lt;String&gt; available = route.getAvailableSeats("A", "B");
 * List&lt;String&gt; booked = route.reserve("A", "B", 2);
 * double price = route.getPrice("A", "B");
 * </pre>
 * 
 * Thread safety: This class is not thread-safe.
 */
public class BusRoute {
    private final String id = "A-B-C-D";
    private final List<String> stops = List.of("A", "B", "C", "D");
    private final int totalSeats = 40;
    private final Set<String> seatIds;
    // seatId -> list of occupied segments (e.g. ["A-B", "B-C"])
    private final Map<String, Set<String>> forwardAllocations = new HashMap<>();
    private final Map<String, Set<String>> reverseAllocations = new HashMap<>();

    private final Map<String, Double> prices = Map.of(
            "A-B", 50.0, "A-C", 100.0, "A-D", 150.0,
            "B-C", 50.0, "B-D", 100.0, "C-D", 50.0);

    /**
     * Default constructor for the {@code BusRoute} class.
     * 
     * Initializes the {@code seatIds} set and the seat allocation maps for the bus
     * route.
     * For each seat (from 1 to {@code totalSeats}), creates a seat identifier
     * (e.g., "1A"),
     * adds it to the {@code seatIds} set, and initializes corresponding entries in
     * the
     * {@code seatAllocations}, {@code forwardAllocations}, and
     * {@code reverseAllocations} maps.
     * Each seat allocation map entry is initialized with an empty {@code HashSet}.
     */
    public BusRoute() {
        seatIds = new HashSet<>();
        // 10 rows (1-10), 4 seats per row (A-D)
        for (int row = 1; row <= 10; row++) {
            for (char seatLetter = 'A'; seatLetter <= 'D'; seatLetter++) {
                String seatId = row + String.valueOf(seatLetter);
                seatIds.add(seatId);
                forwardAllocations.put(seatId, new HashSet<>());
                reverseAllocations.put(seatId, new HashSet<>());
            }
        }
    }

    /**
     * Returns the list of stops for this bus route.
     *
     * @return a list of stop names as strings
     */
    public List<String> getStops() {
        return stops;
    }

    /**
     * Returns a map containing the prices for the bus route.
     *
     * @return a map of price categories to their respective prices
     */
    public Map<String, Double> getPrices() {
        return prices;
    }

    /**
     * Returns the total number of seats available on this bus route.
     *
     * @return the total number of seats
     */
    public int getTotalSeats() {
        return totalSeats;
    }

    /**
     * Returns a copy of the price table map for external access.
     * Modifications to the returned map do not affect the internal price table.
     *
     * @return a copy of the prices map
     */
    public Map<String, Double> getPriceTable() {
        return new HashMap<>(prices);
    }

    /** Returns true if the route is in the forward direction (A to D) */
    private boolean isForward(String from, String to) {
        return stops.indexOf(from) < stops.indexOf(to);
    }

    /** Returns true if the two segments overlap along the A–B–C–D path */
    private boolean overlaps(String from1, String to1, String from2, String to2, boolean forward) {
        int s1 = stops.indexOf(from1);
        int e1 = stops.indexOf(to1);
        int s2 = stops.indexOf(from2);
        int e2 = stops.indexOf(to2);
        if (forward)
            return !(e1 <= s2 || e2 <= s1);
        else
            return !(s1 <= e2 || s2 <= e1);
    }

    private Map<String, Set<String>> getSeatAllocations(String from, String to) {
        return isForward(from, to) ? forwardAllocations : reverseAllocations;
    }

    /**
     * Retrieves all available seat IDs for a given segment.
     * Seats that overlap with existing reservations on this segment
     * or overlapping segments are excluded.
     * 
     * @param from the origin stop
     * @param to   the destination stop
     * @return list of available seat IDs
     */
    public List<String> getAvailableSeats(String from, String to) {
        List<String> available = new ArrayList<>();
        Map<String, Set<String>> allocations = getSeatAllocations(from, to);
        for (String seat : seatIds) {
            boolean taken = allocations.get(seat).stream()
                    .map(seg -> seg.split("-"))
                    .anyMatch(seg -> overlaps(from, to, seg[0], seg[1], isForward(from, to)));
            if (!taken)
                available.add(seat);
        }
        return available;
    }

    /**
     * Reserves a specified number of seats for a given segment.
     * 
     * @param from  the origin stop
     * @param to    the destination stop
     * @param count number of seats requested
     * @return list of seat IDs successfully booked
     */
    public List<String> reserve(String from, String to, int count) {
        List<String> available = getAvailableSeats(from, to);
        if (available.size() < count)
            return List.of();
        List<String> booked = new ArrayList<>();
        Map<String, Set<String>> allocations = getSeatAllocations(from, to);
        for (int i = 0; i < count; i++) {
            String seat = available.get(i);
            allocations.get(seat).add(from + "-" + to);
            booked.add(seat);
        }
        return booked;
    }

    /**
     * Returns the price for a given segment.
     * 
     * @param from the origin stop
     * @param to   the destination stop
     * @return price for the segment, or 0.0 if not found
     */
    public double getPrice(String from, String to) {
        return prices.getOrDefault(from + "-" + to, 0.0);
    }

    /**
     * Calculates the total price for a given segment and number of passengers.
     * <p>
     * This method retrieves the price per seat for the segment from {@link #getPrice(String, String)},
     * multiplies it by the number of passengers, and returns the total price.
     * </p>
     *
     * @param from the origin stop
     * @param to the destination stop
     * @param passengers the number of passengers
     * @return the total price for all passengers for the specified segment; returns 0.0 if the segment is invalid
     */
    public double getPrice(String from, String to, int passengers) {
        double pricePerSeat = getPrice(from, to);
        return pricePerSeat * passengers;
    }

    /**
     * Resets all seat allocations for both forward and reverse directions.
     */
    public void reset() {
        forwardAllocations.values().forEach(Set::clear);
        reverseAllocations.values().forEach(Set::clear);
    }

    /**
     * Returns a snapshot of the seat allocations map for the specified direction.
     * 
     * @param forward true for forward allocations, false for reverse allocations
     * @return a shallow copy of the seat allocations map
     */
    public Map<String, Set<String>> getSeatAllocationsSnapshot(boolean forward) {
        // shallow copy so we don't leak internal sets
        Map<String, Set<String>> copy = new HashMap<>();
        if (forward)
            forwardAllocations.forEach((k, v) -> copy.put(k, new HashSet<>(v)));
        else
            reverseAllocations.forEach((k, v) -> copy.put(k, new HashSet<>(v)));

        return copy;
    }
}