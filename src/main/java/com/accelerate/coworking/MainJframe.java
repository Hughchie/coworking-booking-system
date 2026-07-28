package com.accelerate.coworking;

import com.accelerate.coworking.panels.SidebarPanel;
import com.accelerate.coworking.panels.FooterPanel;
import com.accelerate.coworking.panels.LoginPanel;
import com.accelerate.coworking.panels.HomePanel;
import com.accelerate.coworking.panels.ClientPanel;
import com.accelerate.coworking.panels.RoomPanel;
import com.accelerate.coworking.panels.NewBookingPanel;
import com.accelerate.coworking.panels.BookingListPanel;
import com.accelerate.coworking.panels.WifiAccessPanel;
import com.accelerate.coworking.panels.ReportsPanel;

import javax.swing.*;
import java.awt.*;

public class MainJframe extends JFrame {

    // ----- Shared session state (FR-6, MainJFrame_Requirements.md) -----
    private int currentUserId = -1;
    private String currentUserRole = null;

    // ----- Layout containers -----
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final SidebarPanel sidebarPanel1 = new SidebarPanel();
    private final FooterPanel footerPanel1 = new FooterPanel();

    // ----- Panel instances (created once, reused across navigation) -----
    private final LoginPanel loginPanel;
    private final HomePanel homePanel;
    private final ClientPanel clientPanel;
    private final RoomPanel roomPanel;
    private final NewBookingPanel newBookingPanel;
    private final BookingListPanel bookingListPanel;
    private final WifiAccessPanel wifiAccessPanel;
    private final ReportsPanel reportsPanel;

    public MainJframe() {
        setTitle("Co-Working Space Booking & Wi-Fi Access Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        // NOTE: panel constructors below assume the updated signature
        // YourPanel(MainJframe mainFrame) — see Requirements docs (§2 in
        // UI_Requirements_and_Regulations.md). Panels must be retrofitted
        // to accept this parameter before this file will compile.
        loginPanel = new LoginPanel(this);
        homePanel = new HomePanel(this);
        clientPanel = new ClientPanel(this);
        roomPanel = new RoomPanel(this);
        newBookingPanel = new NewBookingPanel(this);
        bookingListPanel = new BookingListPanel(this);
        wifiAccessPanel = new WifiAccessPanel(this);
        reportsPanel = new ReportsPanel(this);

        buildContentPanel();

        // SidebarPanel needs a reference back to this frame to delegate
        // navigation/logout clicks (SidebarPanel_Requirements.md FR-2, FR-3).
        sidebarPanel1.setMainFrame(this);

        setLayout(new BorderLayout());
        add(sidebarPanel1, BorderLayout.WEST);

        // The footer (per code.html mockup) is `position: fixed; left:
        // sidebar-width` — it spans from the sidebar's right edge to the
        // window's right edge, NOT the full window width. Wrapping
        // contentPanel + footerPanel1 together and docking that combo in
        // CENTER (next to the WEST sidebar) reproduces that: the footer
        // only stretches across the area beside the sidebar, and the
        // sidebar remains full height, unaffected by the footer's height.
        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.add(contentPanel, BorderLayout.CENTER);
        rightSide.add(footerPanel1, BorderLayout.SOUTH);
        add(rightSide, BorderLayout.CENTER);

        // Sidebar is hidden until login succeeds (FR-2, FR-5 on SidebarPanel)
        sidebarPanel1.setVisible(true);

        // App always starts on the login card
        cardLayout.show(contentPanel, AppConstants.CARD_LOGIN);
    }

    private void buildContentPanel() {
        contentPanel.add(loginPanel, AppConstants.CARD_LOGIN);
        contentPanel.add(homePanel, AppConstants.CARD_HOME);
        contentPanel.add(clientPanel, AppConstants.CARD_CLIENT);
        contentPanel.add(roomPanel, AppConstants.CARD_ROOM);
        contentPanel.add(newBookingPanel, AppConstants.CARD_NEW_BOOKING);
        contentPanel.add(bookingListPanel, AppConstants.CARD_BOOKING_LIST);
        contentPanel.add(wifiAccessPanel, AppConstants.CARD_WIFI);
        contentPanel.add(reportsPanel, AppConstants.CARD_REPORTS);
    }

    // =====================================================================
    // Navigation — this is the method SidebarPanel calls on every button
    // click (SidebarPanel_Requirements.md FR-2).
    // =====================================================================

    public void showCard(String cardName) {
        try {
            cardLayout.show(contentPanel, cardName);
            sidebarPanel1.setActiveCard(cardName);
            refreshCurrentCard(cardName);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Something went wrong loading this screen.",
                    "Navigation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshCurrentCard(String cardName) {
        switch (cardName) {
            case AppConstants.CARD_HOME -> homePanel.refreshData();
            case AppConstants.CARD_CLIENT -> clientPanel.refreshData();
            case AppConstants.CARD_ROOM -> roomPanel.refreshData();
            case AppConstants.CARD_NEW_BOOKING -> newBookingPanel.refreshData();
            case AppConstants.CARD_BOOKING_LIST -> bookingListPanel.refreshData();
            case AppConstants.CARD_WIFI -> wifiAccessPanel.refreshData();
            case AppConstants.CARD_REPORTS -> reportsPanel.refreshData();
            default -> { /* CARD_LOGIN has no refreshData — no session yet */ }
        }
    }

    /**
     * Cross-panel routing example (FR-7 in MainJFrame_Requirements.md):
     * jump straight to Wi-Fi Access for a specific booking, without
     * BookingListPanel and WifiAccessPanel referencing each other directly.
     *
     * NOTE: WifiAccessPanel.loadForBooking(int) does not exist yet — add it
     * when that panel's real logic is implemented.
     */
    public void goToWifiAccess(int bookingId) {
        wifiAccessPanel.loadForBooking(bookingId);
        showCard(AppConstants.CARD_WIFI);
    }

    // =====================================================================
    // Session lifecycle — these are the methods SidebarPanel's Logout
    // button calls, and what LoginPanel calls on successful authentication.
    // =====================================================================

    /**
     * Called by LoginPanel after successful authentication.
     */
    public void onLoginSuccess(int userId, String role) {
        this.currentUserId = userId;
        this.currentUserRole = role;

        boolean isAdmin = "ADMIN".equalsIgnoreCase(role);
        sidebarPanel1.setRoomsButtonVisible(isAdmin);

        sidebarPanel1.setVisible(true);
        showCard(AppConstants.CARD_HOME);
    }

    /**
     * Called directly by SidebarPanel's Logout button
     * (SidebarPanel_Requirements.md FR-3).
     */
    public void logout() {
        currentUserId = -1;
        currentUserRole = null;
        sidebarPanel1.setVisible(false);
        showCard(AppConstants.CARD_LOGIN);
    }

    public int getCurrentUserId() {
        return currentUserId;
    }

    public String getCurrentUserRole() {
        return currentUserRole;
    }

    // =====================================================================
    // Entry point
    // =====================================================================

    public static void main(String[] args) {
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new MainJframe().setVisible(true));
    }
}