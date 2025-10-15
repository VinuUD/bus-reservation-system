package com.enactor.bus.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

public class BusRouteTest {

    private BusRoute route;

    @BeforeEach
    void setup() {
        route = new BusRoute();
    }

    @Test
    void testForwardSeatReservation() {
        List<String> seats = route.reserve("A", "C", 1);
        assertEquals(1, seats.size());
        String seat = seats.get(0);
        assertTrue(seat.matches("[1-9]A|10A|[1-9]B|10B|[1-9]C|10C|[1-9]D|10D"), "Seat ID format should be like '1A' to '10D'");
        assertTrue(route.getAvailableSeats("A", "B").size() < 40);
        assertTrue(route.getAvailableSeats("B", "C").size() < 40);
        assertEquals(40, route.getAvailableSeats("C", "D").size(), "C→D should be unaffected");
    }

    @Test
    void testReverseSeatReservation() {
        List<String> seats = route.reserve("D", "B", 1);
        assertEquals(1, seats.size());
        String seat = seats.get(0);
        assertTrue(seat.matches("[1-9]A|10A|[1-9]B|10B|[1-9]C|10C|[1-9]D|10D"), "Seat ID format should be like '1A' to '10D'");
        assertTrue(route.getAvailableSeats("D", "C").size() < 40);
        assertTrue(route.getAvailableSeats("C", "B").size() < 40);
        assertEquals(40, route.getAvailableSeats("B", "A").size(), "B→A should be unaffected");
    }

    @Test
    void testPriceRetrieval() {
        double priceSingle = route.getPrice("A", "D");
        assertEquals(150.0, priceSingle, 0.001);

        double totalPrice = route.getPrice("A", "D", 3);
        assertEquals(450.0, totalPrice, 0.001);

        double priceShort = route.getPrice("C", "D");
        assertEquals(50.0, priceShort, 0.001);

        double totalPriceShort = route.getPrice("C", "D", 2);
        assertEquals(100.0, totalPriceShort, 0.001);
    }

    @Test
    void testResetClearsAllocations() {
        route.reserve("A", "C", 2);
        route.reset();
        assertEquals(40, route.getAvailableSeats("A", "C").size());
    }

    @Test
    void testGetTotalSeats() {
        int totalSeats = route.getTotalSeats();
        assertEquals(40, totalSeats);
    }

    @Test
    void testGetPriceTable() {
        Map<String, Double> priceTable = route.getPriceTable();
        assertNotNull(priceTable);
        assertTrue(priceTable.containsKey("A-B"), "Price table should contain route A-B");
        assertTrue(priceTable.containsKey("B-C"), "Price table should contain route B-C");
        assertTrue(priceTable.containsKey("C-D"), "Price table should contain route C-D");
        assertEquals(50.0, priceTable.get("A-B"), 0.001);
        assertEquals(50.0, priceTable.get("B-C"), 0.001);
        assertEquals(50.0, priceTable.get("C-D"), 0.001);
    }
}