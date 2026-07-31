package com.accelerate.coworking.panels;

import com.accelerate.coworking.AppConstants;
import com.accelerate.coworking.MainJframe;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * SidebarPanel — left navigation column ONLY.
 *
 * Matches code.html's <nav>: brand row, "Management Console" label,
 * nav links, Logout at the bottom. Fixed 200px width, full height.
 *
 * This panel does NOT build a footer. The footer is a fully separate
 * component (FooterPanel) docked next to this panel in MainJframe, not
 * inside it — see FooterPanel.java. Keeping these two panels strictly
 * separate (one owns the left column, one owns the bottom-right strip)
 * is what avoids the "two footers fighting" bug from before, where a
 * leftover footer built inside this class collided with the real one.
 */
public class SidebarPanel extends javax.swing.JPanel {

    public static final int WIDTH = 200; // single source of truth for sidebar width

    private MainJframe mainFrame;

    private static final Color COLOR_SIDEBAR_BG = new Color(0x1B, 0x3A, 0x6B); // primary-container
    private static final Color COLOR_ACTIVE_BG = new Color(0xF5, 0x82, 0x1F);  // secondary-container
    private static final Color COLOR_HOVER_BG = new Color(0x29, 0x46, 0x78);
    private static final Color COLOR_ACTIVE_FG = Color.WHITE;
    private static final Color COLOR_INACTIVE_FG = Color.WHITE;
    private static final Color COLOR_SECTION_LABEL = new Color(0xF5, 0x82, 0x1F);
    private static final Color COLOR_LOGO_CHIP_BG = new Color(0x96, 0x49, 0x00);
    private static final Color COLOR_BORDER_SUBTLE = new Color(255, 255, 255, 26);

    private JLabel lblAppTitle;
    private JButton btnHome;
    private JButton btnClients;
    private JButton btnRooms;
    private JButton btnBookings;
    private JButton btnWifi;
    private JButton btnReports;
    private JButton btnLogout;

    private String activeCardName = null;

    public SidebarPanel() {
        initComponents();
        buildSidebarContent();
    }

    public void setMainFrame(MainJframe frame) {
        this.mainFrame = frame;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, WIDTH, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 700, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void buildSidebarContent() {
        removeAll();
        setLayout(new BorderLayout());
        setBackground(COLOR_SIDEBAR_BG);
        setPreferredSize(new Dimension(WIDTH, 0));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(COLOR_SIDEBAR_BG);
        top.add(buildBrandRow());
        top.add(buildSectionLabel());

        add(top, BorderLayout.NORTH);
        add(buildNavigation(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);
    }

    private JPanel buildBrandRow() {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setBackground(COLOR_SIDEBAR_BG);
        row.setBorder(new EmptyBorder(20, 20, 8, 20));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logoChip = new JLabel("\uD83D\uDE80");
        logoChip.setOpaque(true);
        logoChip.setBackground(COLOR_LOGO_CHIP_BG);
        logoChip.setForeground(Color.WHITE);
        logoChip.setHorizontalAlignment(SwingConstants.CENTER);
        logoChip.setVerticalAlignment(SwingConstants.TOP);
        logoChip.setPreferredSize(new Dimension(32, 32));
        logoChip.setMaximumSize(new Dimension(32, 32));
        logoChip.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Wrapped to 2 lines so the full name is visible within 200px
        // instead of clipping ("Accelerate Integrated" / "Solutions").
        lblAppTitle = new JLabel("<html><div style='width:130px'>Accelerate Integrated Solutions</div></html>");
        lblAppTitle.setForeground(Color.WHITE);
        lblAppTitle.setFont(new Font("Segoe UI", Font.BOLD, 11)); // TODO: Hanken Grotesk Bold if font is registered
        lblAppTitle.setBorder(new EmptyBorder(0, 8, 0, 0));
        lblAppTitle.setVerticalAlignment(SwingConstants.TOP);

        row.add(logoChip);
        row.add(lblAppTitle);
        return row;
    }

    private JPanel buildSectionLabel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_SIDEBAR_BG);
        panel.setBorder(new javax.swing.border.CompoundBorder(
                new MatteBorder(1, 0, 0, 0, COLOR_BORDER_SUBTLE),
                new EmptyBorder(16, 20, 16, 20)));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel("Management Console");
        label.setForeground(COLOR_SECTION_LABEL);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13)); // TODO: Hanken Grotesk Bold 13
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        return panel;
    }

    private JPanel buildNavigation() {
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(COLOR_SIDEBAR_BG);

        btnHome = createNavButton("Home");
        btnClients = createNavButton("Clients");
        btnRooms = createNavButton("Rooms");
        btnBookings = createNavButton("Bookings");
        btnWifi = createNavButton("Wi-Fi Access");
        btnReports = createNavButton("Reports");

        btnHome.addActionListener(e -> mainFrame.showCard(AppConstants.CARD_HOME));
        btnClients.addActionListener(e -> mainFrame.showCard(AppConstants.CARD_CLIENT));
        btnRooms.addActionListener(e -> mainFrame.showCard(AppConstants.CARD_ROOM));
        btnBookings.addActionListener(e -> mainFrame.showCard(AppConstants.CARD_BOOKING_LIST));
        btnWifi.addActionListener(e -> mainFrame.showCard(AppConstants.CARD_WIFI));
        btnReports.addActionListener(e -> mainFrame.showCard(AppConstants.CARD_REPORTS));

        nav.add(btnHome);
        nav.add(btnClients);
        nav.add(btnRooms);
        nav.add(btnBookings);
        nav.add(btnWifi);
        nav.add(btnReports);
        return nav;
    }

    private JPanel buildBottom() {
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBackground(COLOR_SIDEBAR_BG);
        bottom.setBorder(new EmptyBorder(0, 0, 20, 0));

        btnLogout = createNavButton("Logout");
        btnLogout.addActionListener(e -> mainFrame.logout());
        bottom.add(btnLogout);
        return bottom;
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.setBorder(new EmptyBorder(10, 20, 10, 16));
        button.setFocusable(false);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13)); // TODO: Hanken Grotesk Regular 13
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        setInactiveStyle(button);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!isActiveButton(button)) button.setBackground(COLOR_HOVER_BG);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!isActiveButton(button)) setInactiveStyle(button);
            }
        });

        return button;
    }

    private boolean isActiveButton(JButton button) {
        return button == getButtonForCard(activeCardName);
    }

    private JButton getButtonForCard(String cardName) {
        if (cardName == null) return null;
        return switch (cardName) {
            case AppConstants.CARD_HOME -> btnHome;
            case AppConstants.CARD_CLIENT -> btnClients;
            case AppConstants.CARD_ROOM -> btnRooms;
            case AppConstants.CARD_BOOKING_LIST -> btnBookings;
            case AppConstants.CARD_WIFI -> btnWifi;
            case AppConstants.CARD_REPORTS -> btnReports;
            default -> null;
        };
    }

    private void setActiveStyle(JButton button) {
        button.setBackground(COLOR_ACTIVE_BG);
        button.setForeground(COLOR_ACTIVE_FG);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBorder(new javax.swing.border.CompoundBorder(
                new MatteBorder(0, 4, 0, 0, COLOR_ACTIVE_BG.darker()),
                new EmptyBorder(10, 16, 10, 16)));
    }

    private void setInactiveStyle(JButton button) {
        button.setBackground(COLOR_SIDEBAR_BG);
        button.setForeground(COLOR_INACTIVE_FG);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setBorder(new EmptyBorder(10, 20, 10, 16));
    }

    public void setActiveCard(String cardName) {
        this.activeCardName = cardName;
        JButton[] allButtons = { btnHome, btnClients, btnRooms, btnBookings, btnWifi, btnReports };
        for (JButton btn : allButtons) setInactiveStyle(btn);
        JButton activeButton = getButtonForCard(cardName);
        if (activeButton != null) setActiveStyle(activeButton);
    }

    public void setRoomsButtonVisible(boolean visible) {
        btnRooms.setVisible(visible);
    }
}