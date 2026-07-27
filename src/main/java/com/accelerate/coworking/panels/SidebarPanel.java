package com.accelerate.coworking.panels;

import com.accelerate.coworking.AppConstants;
import com.accelerate.coworking.MainJframe;

import javax.swing.*;
import java.awt.*;

public class SidebarPanel extends javax.swing.JPanel {

    private MainJframe mainFrame;

    // Brand colors (Accelerate navy/amber — see UI_Requirements_and_Regulations.md §5)
    private static final Color COLOR_SIDEBAR_BG = new Color(0x1B3A6B);   // navy
    private static final Color COLOR_ACTIVE_BG = new Color(0xF5821F);   // amber
    private static final Color COLOR_ACTIVE_FG = new Color(0xFFFFFF);
    private static final Color COLOR_INACTIVE_FG = new Color(255, 255, 255, 204);

    private JLabel sidebarTitle;
    private JButton navHomeBtn;
    private JButton navClientsBtn;
    private JButton navRoomsBtn;
    private JButton navNewBookingBtn;
    private JButton navBookingListBtn;
    private JButton navWifiBtn;
    private JButton navReportsBtn;
    private JButton navLogoutBtn;

    public SidebarPanel() {
        initComponents();
        buildSidebarContent();
    }

    // FR: MainJFrame sets itself so this panel can delegate clicks to it.
    public void setMainFrame(MainJframe frame) {
        this.mainFrame = frame;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 220, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 700, Short.MAX_VALUE)
        );
    }// </editor-fold>

    /**
     * Builds the actual sidebar content (title + nav buttons) in code,
     * same approach Laundry Service used for its SidebarPanel — the
     * .form file stays a blank canvas, everything visual is assembled
     * here so button styling/state logic can live in one place.
     */
    private void buildSidebarContent() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(COLOR_SIDEBAR_BG);
        setPreferredSize(new Dimension(220, 0));

        sidebarTitle = new JLabel("Co-Working System");
        sidebarTitle.setForeground(Color.WHITE);
        sidebarTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        sidebarTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebarTitle.setBorder(BorderFactory.createEmptyBorder(24, 0, 24, 0));
        add(sidebarTitle);

        navHomeBtn = createNavButton("Home");
        navClientsBtn = createNavButton("Clients");
        navRoomsBtn = createNavButton("Rooms");
        navNewBookingBtn = createNavButton("New Booking");
        navBookingListBtn = createNavButton("Bookings");
        navWifiBtn = createNavButton("Wi-Fi Access");
        navReportsBtn = createNavButton("Reports");
        navLogoutBtn = createNavButton("Logout");

        navHomeBtn.addActionListener(e -> mainFrame.showCard(AppConstants.CARD_HOME));
        navClientsBtn.addActionListener(e -> mainFrame.showCard(AppConstants.CARD_CLIENT));
        navRoomsBtn.addActionListener(e -> mainFrame.showCard(AppConstants.CARD_ROOM));
        navNewBookingBtn.addActionListener(e -> mainFrame.showCard(AppConstants.CARD_NEW_BOOKING));
        navBookingListBtn.addActionListener(e -> mainFrame.showCard(AppConstants.CARD_BOOKING_LIST));
        navWifiBtn.addActionListener(e -> mainFrame.showCard(AppConstants.CARD_WIFI));
        navReportsBtn.addActionListener(e -> mainFrame.showCard(AppConstants.CARD_REPORTS));
        navLogoutBtn.addActionListener(e -> mainFrame.logout());

        add(navHomeBtn);
        add(navClientsBtn);
        add(navRoomsBtn);
        add(navNewBookingBtn);
        add(navBookingListBtn);
        add(navWifiBtn);
        add(navReportsBtn);
        add(Box.createVerticalGlue());
        add(navLogoutBtn);
        add(Box.createVerticalStrut(20));
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusable(false);
        setInactiveStyle(button);
        return button;
    }

    private void setActiveStyle(JButton button) {
        button.setBackground(COLOR_ACTIVE_BG);
        button.setForeground(COLOR_ACTIVE_FG);
        button.setOpaque(true);
        button.setBorderPainted(false);
    }

    private void setInactiveStyle(JButton button) {
        button.setBackground(COLOR_SIDEBAR_BG);
        button.setForeground(COLOR_INACTIVE_FG);
        button.setOpaque(true);
        button.setBorderPainted(false);
    }

    // FR-4: highlight whichever button matches the currently visible card.
    public void setActiveCard(String cardName) {
        JButton[] allButtons = {
            navHomeBtn, navClientsBtn, navRoomsBtn, navNewBookingBtn,
            navBookingListBtn, navWifiBtn, navReportsBtn
        };
        for (JButton btn : allButtons) {
            setInactiveStyle(btn);
        }

        switch (cardName) {
            case AppConstants.CARD_HOME -> setActiveStyle(navHomeBtn);
            case AppConstants.CARD_CLIENT -> setActiveStyle(navClientsBtn);
            case AppConstants.CARD_ROOM -> setActiveStyle(navRoomsBtn);
            case AppConstants.CARD_NEW_BOOKING -> setActiveStyle(navNewBookingBtn);
            case AppConstants.CARD_BOOKING_LIST -> setActiveStyle(navBookingListBtn);
            case AppConstants.CARD_WIFI -> setActiveStyle(navWifiBtn);
            case AppConstants.CARD_REPORTS -> setActiveStyle(navReportsBtn);
            default -> { /* CARD_LOGIN: sidebar isn't visible yet, nothing to highlight */ }
        }
    }

    // FR-6: role-based visibility — MainJFrame calls this after login.
    public void setRoomsButtonVisible(boolean visible) {
        navRoomsBtn.setVisible(visible);
    }
}
