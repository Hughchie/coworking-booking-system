package com.accelerate.coworking.util;

import com.accelerate.coworking.model.Staff;

public class SessionManager {

    private static Staff currentStaff;

    private SessionManager() {
    }

    public static void login(Staff staff) {
        currentStaff = staff;
    }

    public static void logout() {
        currentStaff = null;
    }

    public static Staff getCurrentStaff() {
        return currentStaff;
    }

    public static boolean isLoggedIn() {
        return currentStaff != null;
    }
}
