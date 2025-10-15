package com.enactor.bus.store;

import com.enactor.bus.model.BusRoute;

/**
 * In-memory singleton data holder for the application's bus route.
 * Provides a single shared instance of BusRoute throughout the application.
 */
public class DataStore {
    private static final BusRoute route = new BusRoute();

    /**
     * Returns the single instance of BusRoute.
     *
     * @return the singleton BusRoute instance
     */
    public static BusRoute getRoute() { return route; }
}