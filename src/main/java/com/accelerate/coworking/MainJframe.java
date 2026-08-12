package com.accelerate.coworking;

import com.accelerate.coworking.panels.BookingListPanel;
import com.accelerate.coworking.panels.ClientPanel;
import com.accelerate.coworking.panels.FooterPanel;
import com.accelerate.coworking.panels.HeaderPanel;
import com.accelerate.coworking.panels.HomePanel;
import com.accelerate.coworking.panels.LoginPanel;
import com.accelerate.coworking.panels.NewBookingPanel;
import com.accelerate.coworking.panels.ReportsPanel;
import com.accelerate.coworking.panels.RoomPanel;
import com.accelerate.coworking.panels.SidebarPanel;
import com.accelerate.coworking.panels.StaffAccountsPanel;
import com.accelerate.coworking.panels.WifiAccessPanel;
import com.accelerate.coworking.security.RolePermissions;
import com.accelerate.coworking.ui.AppTheme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class MainJframe extends JFrame {

    private int currentUserId = -1;
    private String currentUserName;
    private String currentUserRole;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final HeaderPanel headerPanel1 = new HeaderPanel();
    private final SidebarPanel sidebarPanel1 = new SidebarPanel();
    private final FooterPanel footerPanel1 = new FooterPanel();

    private final LoginPanel loginPanel;
    private final HomePanel homePanel;
    private final ClientPanel clientPanel;
    private final RoomPanel roomPanel;
    private final NewBookingPanel newBookingPanel;
    private final BookingListPanel bookingListPanel;
    private final WifiAccessPanel wifiAccessPanel;
    private final ReportsPanel reportsPanel;
    private final StaffAccountsPanel staffAccountsPanel;

    public MainJframe() {
        setTitle("Co-Working Space Booking and Wi-Fi Access Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setResizable(true);

        loginPanel = new LoginPanel(this);
        homePanel = new HomePanel(this);
        clientPanel = new ClientPanel(this);
        roomPanel = new RoomPanel(this);
        newBookingPanel = new NewBookingPanel(this);
        bookingListPanel = new BookingListPanel(this);
        wifiAccessPanel = new WifiAccessPanel(this);
        reportsPanel = new ReportsPanel(this);
        staffAccountsPanel = new StaffAccountsPanel(this);

        buildContentPanel();
        wireSharedShell();
        buildFrameLayout();
        showLoggedOutShell();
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
        contentPanel.add(staffAccountsPanel, AppConstants.CARD_STAFF_ACCOUNTS);
    }

    private void wireSharedShell() {
        headerPanel1.setMainFrame(this);
        sidebarPanel1.setMainFrame(this);
    }

    private void buildFrameLayout() {
        setLayout(new BorderLayout());
        add(headerPanel1, BorderLayout.NORTH);

        JPanel bodyPanel = new JPanel(new BorderLayout());
        bodyPanel.add(sidebarPanel1, BorderLayout.WEST);

        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.add(contentPanel, BorderLayout.CENTER);
        rightSide.add(footerPanel1, BorderLayout.SOUTH);

        bodyPanel.add(rightSide, BorderLayout.CENTER);
        add(bodyPanel, BorderLayout.CENTER);
    }

    public void showCard(String cardName) {
        if (!RolePermissions.canAccessCard(currentUserRole, cardName)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Your staff role is not authorized to open this module.",
                    "Access Denied",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            cardLayout.show(contentPanel, cardName);
            sidebarPanel1.setActiveCard(cardName);
            refreshCurrentCard(cardName);
        } catch (Exception exception) {
            exception.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Something went wrong loading this screen.",
                    "Navigation Error",
                    JOptionPane.ERROR_MESSAGE
            );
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
            case AppConstants.CARD_STAFF_ACCOUNTS -> staffAccountsPanel.refreshData();
            case AppConstants.CARD_LOGIN -> loginPanel.refreshData();
            default -> {
            }
        }
    }

    public void goToWifiAccess(int bookingId) {
        if (!RolePermissions.canAccessCard(
                currentUserRole,
                AppConstants.CARD_WIFI
        )) {
            JOptionPane.showMessageDialog(
                    this,
                    "Your staff role is not authorized to manage Wi-Fi access.",
                    "Access Denied",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        wifiAccessPanel.loadForBooking(bookingId);
        showCard(AppConstants.CARD_WIFI);
    }

    public void onLoginSuccess(
            int userId,
            String fullName,
            String role
    ) {
        currentUserId = userId;
        currentUserName = fullName;
        currentUserRole = role;

        sidebarPanel1.setCurrentUser(fullName, role);
        sidebarPanel1.applyRolePermissions(role);

        showLoggedInShell();
        showCard(AppConstants.CARD_HOME);
    }

    /**
     * Retained for compatibility with an older LoginPanel signature.
     */
    public void onLoginSuccess(int userId, String role) {
        onLoginSuccess(userId, "Staff User", role);
    }

    public void logout() {
        currentUserId = -1;
        currentUserName = null;
        currentUserRole = null;
        sidebarPanel1.clearCurrentUser();
        showLoggedOutShell();
        showCard(AppConstants.CARD_LOGIN);
    }

    private void showLoggedInShell() {
        headerPanel1.setVisible(true);
        sidebarPanel1.setVisible(true);
        footerPanel1.setVisible(true);
        revalidate();
        repaint();
    }

    private void showLoggedOutShell() {
        headerPanel1.setVisible(false);
        sidebarPanel1.setVisible(false);
        footerPanel1.setVisible(false);
        revalidate();
        repaint();
    }

    public int getCurrentUserId() {
        return currentUserId;
    }

    public String getCurrentUserName() {
        return currentUserName;
    }

    public String getCurrentUserRole() {
        return currentUserRole;
    }

    public static void main(String[] args) {
        AppTheme.install();
        SwingUtilities.invokeLater(() -> new MainJframe().setVisible(true));
    }
}
