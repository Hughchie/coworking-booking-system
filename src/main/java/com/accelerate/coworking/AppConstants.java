package com.accelerate.coworking;

/**
 * Shared card-name constants used by MainJFrame (to register/show cards)
 * and SidebarPanel (to know which name to request). Keeping these in one
 * place avoids two separate copies of the same strings drifting apart.
 */
public final class AppConstants {

    private AppConstants() {
    }

    public static final String CARD_LOGIN = "LOGIN";
    public static final String CARD_HOME = "HOME";
    public static final String CARD_CLIENT = "CLIENT";
    public static final String CARD_ROOM = "ROOM";
    public static final String CARD_NEW_BOOKING = "NEW_BOOKING";
    public static final String CARD_BOOKING_LIST = "BOOKING_LIST";
    public static final String CARD_WIFI = "WIFI";
    public static final String CARD_REPORTS = "REPORTS";
}
