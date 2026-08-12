package com.accelerate.coworking.security;

import com.accelerate.coworking.AppConstants;
import java.util.Locale;

/** Central role-to-screen access rules. */
public final class RolePermissions {

    public static final String ADMIN = "ADMIN";
    public static final String FRONT_DESK = "FRONT_DESK";
    public static final String BOOKING_STAFF = "BOOKING_STAFF";
    public static final String AUTHORIZED_PERSONNEL = "AUTHORIZED_PERSONNEL";

    private RolePermissions() {
    }

    public static boolean canAccessCard(String role, String cardName) {
        if (AppConstants.CARD_LOGIN.equals(cardName)) {
            return true;
        }
        if (role == null || cardName == null) {
            return false;
        }

        return switch (role.trim().toUpperCase(Locale.ENGLISH)) {
            case ADMIN -> true;

            case FRONT_DESK -> isOneOf(
                    cardName,
                    AppConstants.CARD_HOME,
                    AppConstants.CARD_CLIENT,
                    AppConstants.CARD_NEW_BOOKING,
                    AppConstants.CARD_BOOKING_LIST,
                    AppConstants.CARD_WIFI
            );

            case BOOKING_STAFF -> isOneOf(
                    cardName,
                    AppConstants.CARD_HOME,
                    AppConstants.CARD_CLIENT,
                    AppConstants.CARD_NEW_BOOKING,
                    AppConstants.CARD_BOOKING_LIST
            );

            case AUTHORIZED_PERSONNEL -> isOneOf(
                    cardName,
                    AppConstants.CARD_HOME,
                    AppConstants.CARD_BOOKING_LIST,
                    AppConstants.CARD_WIFI
            );

            default -> false;
        };
    }

    private static boolean isOneOf(String value, String... allowedValues) {
        for (String allowedValue : allowedValues) {
            if (allowedValue.equals(value)) {
                return true;
            }
        }
        return false;
    }
}
