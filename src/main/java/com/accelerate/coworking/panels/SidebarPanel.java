package com.accelerate.coworking.panels;

import com.accelerate.coworking.AppConstants;
import com.accelerate.coworking.MainJframe;
import com.accelerate.coworking.security.RolePermissions;
import com.accelerate.coworking.ui.AppTheme;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.util.Locale;

/**
 * Shared left navigation based on application_shell/screen.png.
 * Dashboard is intentionally not listed: users return home by clicking the
 * company brand in HeaderPanel.
 */
public class SidebarPanel extends JPanel {

    public static final int WIDTH = 200;

    private static final Color SIDEBAR_BACKGROUND = AppTheme.PRIMARY;
    private static final Color ACTIVE_BACKGROUND = new Color(0xFF, 0x82, 0x1F);
    private static final Color HOVER_BACKGROUND = new Color(0x29, 0x46, 0x78);
    private static final Color SECTION_COLOR = new Color(0xFF, 0x94, 0x34);
    private static final Color DIVIDER_COLOR = new Color(255, 255, 255, 35);

    private MainJframe mainFrame;
    private String activeCardName;

    private JButton btnClients;
    private JButton btnRooms;
    private JButton btnNewBooking;
    private JButton btnBookings;
    private JButton btnWifi;
    private JButton btnReports;
    private JButton btnStaffAccounts;
    private JButton btnLogout;

    private final JLabel lblCurrentUserName = new JLabel("Not signed in");
    private final JLabel lblCurrentUserRole = new JLabel(" ");

    public SidebarPanel() {
        buildSidebar();
    }

    public void setMainFrame(MainJframe mainFrame) {
        this.mainFrame = mainFrame;
    }

    private void buildSidebar() {
        removeAll();
        setLayout(new BorderLayout());
        setBackground(SIDEBAR_BACKGROUND);
        setPreferredSize(new Dimension(WIDTH, 0));
        setMinimumSize(new Dimension(WIDTH, 0));
        setMaximumSize(new Dimension(WIDTH, Integer.MAX_VALUE));

        add(createTopArea(), BorderLayout.NORTH);
        add(createNavigation(), BorderLayout.CENTER);
        add(createBottomArea(), BorderLayout.SOUTH);
    }

    private JPanel createTopArea() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(24, 20, 18, 12));

        JLabel section = new JLabel("<html>Management<br>Console</html>");
        section.setForeground(SECTION_COLOR);
        section.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 15));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(section);
        return panel;
    }

    private JPanel createNavigation() {
        JPanel navigation = new JPanel();
        navigation.setOpaque(false);
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));
        navigation.setBorder(new EmptyBorder(18, 0, 0, 0));

        btnClients = createNavButton("Clients", NavIconType.CLIENTS);
        btnRooms = createNavButton("Rooms", NavIconType.ROOMS);
        btnNewBooking = createNavButton("New Booking", NavIconType.NEW_BOOKING);
        btnBookings = createNavButton("Bookings", NavIconType.BOOKINGS);
        btnWifi = createNavButton("Wi-Fi Access", NavIconType.WIFI);
        btnReports = createNavButton("Reports", NavIconType.REPORTS);
        btnStaffAccounts = createNavButton("Staff Accounts", NavIconType.STAFF);

        btnClients.addActionListener(event -> navigate(AppConstants.CARD_CLIENT));
        btnRooms.addActionListener(event -> navigate(AppConstants.CARD_ROOM));
        btnNewBooking.addActionListener(event -> navigate(AppConstants.CARD_NEW_BOOKING));
        btnBookings.addActionListener(event -> navigate(AppConstants.CARD_BOOKING_LIST));
        btnWifi.addActionListener(event -> navigate(AppConstants.CARD_WIFI));
        btnReports.addActionListener(event -> navigate(AppConstants.CARD_REPORTS));
        btnStaffAccounts.addActionListener(
                event -> navigate(AppConstants.CARD_STAFF_ACCOUNTS)
        );

        navigation.add(btnClients);
        navigation.add(btnRooms);
        navigation.add(btnNewBooking);
        navigation.add(btnBookings);
        navigation.add(btnWifi);
        navigation.add(btnReports);
        navigation.add(btnStaffAccounts);
        navigation.add(Box.createVerticalGlue());

        return navigation;
    }

    private JPanel createBottomArea() {
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(new MatteBorder(1, 0, 0, 0, DIVIDER_COLOR));

        bottom.add(createCurrentUserPanel());

        btnLogout = createNavButton("Logout", NavIconType.LOGOUT);
        btnLogout.addActionListener(event -> {
            if (mainFrame != null) {
                mainFrame.logout();
            }
        });
        bottom.add(btnLogout);
        return bottom;
    }

    private JPanel createCurrentUserPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(12, 20, 10, 12));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMinimumSize(new Dimension(WIDTH, 70));
        panel.setPreferredSize(new Dimension(WIDTH, 70));
        panel.setMaximumSize(new Dimension(WIDTH, 82));

        JLabel caption = new JLabel("SIGNED IN AS");
        caption.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 9));
        caption.setForeground(new Color(255, 255, 255, 145));
        caption.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblCurrentUserName.setFont(
                new Font(AppTheme.FONT_FAMILY, Font.BOLD, 12)
        );
        lblCurrentUserName.setForeground(Color.WHITE);
        lblCurrentUserName.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblCurrentUserRole.setFont(
                new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 10)
        );
        lblCurrentUserRole.setForeground(SECTION_COLOR);
        lblCurrentUserRole.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(caption);
        panel.add(Box.createVerticalStrut(3));
        panel.add(lblCurrentUserName);
        panel.add(Box.createVerticalStrut(2));
        panel.add(lblCurrentUserRole);
        return panel;
    }

    private JButton createNavButton(String text, NavIconType iconType) {
        JButton button = new JButton(text, new NavigationIcon(iconType, 22));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setHorizontalTextPosition(SwingConstants.RIGHT);
        button.setIconTextGap(14);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMinimumSize(new Dimension(WIDTH, 52));
        button.setPreferredSize(new Dimension(WIDTH, 52));
        button.setMaximumSize(new Dimension(WIDTH, 52));
        button.setFocusable(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFont(new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 14));
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.putClientProperty(
                "FlatLaf.style",
                "arc: 0; borderWidth: 0; focusWidth: 0; innerFocusWidth: 0"
        );
        setInactiveStyle(button);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                if (!isActiveButton(button)) {
                    button.setBackground(HOVER_BACKGROUND);
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {
                if (!isActiveButton(button)) {
                    setInactiveStyle(button);
                }
            }
        });
        return button;
    }

    private void navigate(String cardName) {
        if (mainFrame != null) {
            mainFrame.showCard(cardName);
        }
    }

    private boolean isActiveButton(JButton button) {
        return button == getButtonForCard(activeCardName);
    }

    private JButton getButtonForCard(String cardName) {
        if (cardName == null) {
            return null;
        }

        return switch (cardName) {
            case AppConstants.CARD_CLIENT -> btnClients;
            case AppConstants.CARD_ROOM -> btnRooms;
            case AppConstants.CARD_NEW_BOOKING -> btnNewBooking;
            case AppConstants.CARD_BOOKING_LIST -> btnBookings;
            case AppConstants.CARD_WIFI -> btnWifi;
            case AppConstants.CARD_REPORTS -> btnReports;
            case AppConstants.CARD_STAFF_ACCOUNTS -> btnStaffAccounts;
            default -> null; // HOME intentionally clears every sidebar highlight.
        };
    }

    private void setActiveStyle(JButton button) {
        button.setBackground(ACTIVE_BACKGROUND);
        button.setForeground(Color.WHITE);
        button.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 14));
        button.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 4, 0, 0, ACTIVE_BACKGROUND),
                new EmptyBorder(0, 16, 0, 12)
        ));
    }

    private void setInactiveStyle(JButton button) {
        button.setBackground(SIDEBAR_BACKGROUND);
        button.setForeground(Color.WHITE);
        button.setFont(new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 14));
        button.setBorder(new EmptyBorder(0, 20, 0, 12));
    }

    public void setActiveCard(String cardName) {
        activeCardName = cardName;

        JButton[] navigationButtons = {
            btnClients,
            btnRooms,
            btnNewBooking,
            btnBookings,
            btnWifi,
            btnReports,
            btnStaffAccounts
        };

        for (JButton button : navigationButtons) {
            setInactiveStyle(button);
        }

        JButton activeButton = getButtonForCard(cardName);
        if (activeButton != null) {
            setActiveStyle(activeButton);
        }
    }

    /**
     * Shows only the navigation modules allowed for the authenticated role.
     * MainJframe still performs its own permission check as a second layer.
     */
    public void applyRolePermissions(String role) {
        btnClients.setVisible(RolePermissions.canAccessCard(
                role,
                AppConstants.CARD_CLIENT
        ));
        btnRooms.setVisible(RolePermissions.canAccessCard(
                role,
                AppConstants.CARD_ROOM
        ));
        btnNewBooking.setVisible(RolePermissions.canAccessCard(
                role,
                AppConstants.CARD_NEW_BOOKING
        ));
        btnBookings.setVisible(RolePermissions.canAccessCard(
                role,
                AppConstants.CARD_BOOKING_LIST
        ));
        btnWifi.setVisible(RolePermissions.canAccessCard(
                role,
                AppConstants.CARD_WIFI
        ));
        btnReports.setVisible(RolePermissions.canAccessCard(
                role,
                AppConstants.CARD_REPORTS
        ));
        btnStaffAccounts.setVisible(RolePermissions.canAccessCard(
                role,
                AppConstants.CARD_STAFF_ACCOUNTS
        ));

        setActiveCard(null);
        revalidate();
        repaint();
    }

    public void setCurrentUser(String fullName, String role) {
        String safeName = fullName == null || fullName.isBlank()
                ? "Staff User"
                : fullName.trim();
        String roleLabel = roleDisplayName(role);

        lblCurrentUserName.setText(
                "<html><div style='width: 150px;'>"
                + escapeHtml(safeName)
                + "</div></html>"
        );
        lblCurrentUserName.setToolTipText(safeName);
        lblCurrentUserRole.setText(roleLabel);
        lblCurrentUserRole.setToolTipText(roleLabel);
    }

    public void clearCurrentUser() {
        lblCurrentUserName.setText("Not signed in");
        lblCurrentUserName.setToolTipText(null);
        lblCurrentUserRole.setText(" ");
        lblCurrentUserRole.setToolTipText(null);
    }

    private String roleDisplayName(String role) {
        if (role == null || role.isBlank()) {
            return "Staff";
        }

        return switch (role.trim().toUpperCase(Locale.ENGLISH)) {
            case RolePermissions.ADMIN -> "Administrator";
            case RolePermissions.FRONT_DESK -> "Front Desk Staff";
            case RolePermissions.BOOKING_STAFF -> "Booking Staff";
            case RolePermissions.AUTHORIZED_PERSONNEL ->
                "Authorized Personnel";
            default -> role.trim().replace('_', ' ');
        };
    }

    private String escapeHtml(String text) {
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    /**
     * Retained for compatibility with older MainJframe versions.
     */
    public void setRoomsButtonVisible(boolean visible) {
        btnRooms.setVisible(visible);
        revalidate();
        repaint();
    }

    private enum NavIconType {
        CLIENTS,
        ROOMS,
        NEW_BOOKING,
        BOOKINGS,
        WIFI,
        REPORTS,
        STAFF,
        LOGOUT
    }

    /** Compact vector icons inspired by the Stitch shell. */
    private static final class NavigationIcon implements Icon {

        private final NavIconType type;
        private final int size;

        private NavigationIcon(NavIconType type, int size) {
            this.type = type;
            this.size = size;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(component.getForeground());
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                switch (type) {
                    case CLIENTS -> paintClients(g2);
                    case ROOMS -> paintRooms(g2);
                    case NEW_BOOKING -> paintNewBooking(g2);
                    case BOOKINGS -> paintBookings(g2);
                    case WIFI -> paintWifi(g2);
                    case REPORTS -> paintReports(g2);
                    case STAFF -> paintStaff(g2);
                    case LOGOUT -> paintLogout(g2);
                }
            } finally {
                g2.dispose();
            }
        }

        private void paintClients(Graphics2D g2) {
            g2.draw(new Ellipse2D.Double(4, 3, 6, 6));
            g2.draw(new Ellipse2D.Double(12, 4, 5, 5));
            g2.draw(new Arc2D.Double(1, 9, 12, 10, 0, 180, Arc2D.OPEN));
            g2.draw(new Arc2D.Double(10, 10, 10, 8, 0, 180, Arc2D.OPEN));
        }

        private void paintRooms(Graphics2D g2) {
            g2.draw(new Rectangle2D.Double(4, 2, 12, 18));
            g2.draw(new Rectangle2D.Double(8, 5, 8, 15));
            g2.fill(new Ellipse2D.Double(12.5, 12, 2, 2));
            g2.draw(new Line2D.Double(3, 20, 18, 20));
        }

        private void paintNewBooking(Graphics2D g2) {
            g2.draw(new Rectangle2D.Double(3, 4, 16, 15));
            g2.draw(new Line2D.Double(3, 8, 19, 8));
            g2.draw(new Line2D.Double(7, 2, 7, 6));
            g2.draw(new Line2D.Double(15, 2, 15, 6));
            g2.draw(new Line2D.Double(11, 11, 11, 17));
            g2.draw(new Line2D.Double(8, 14, 14, 14));
        }

        private void paintBookings(Graphics2D g2) {
            g2.draw(new Rectangle2D.Double(3, 4, 16, 16));
            g2.draw(new Line2D.Double(3, 8, 19, 8));
            g2.draw(new Line2D.Double(7, 2, 7, 6));
            g2.draw(new Line2D.Double(15, 2, 15, 6));
            g2.draw(new Line2D.Double(7, 12, 15, 12));
            g2.draw(new Line2D.Double(7, 16, 13, 16));
        }

        private void paintWifi(Graphics2D g2) {
            g2.draw(new Arc2D.Double(1, 3, 20, 15, 35, 110, Arc2D.OPEN));
            g2.draw(new Arc2D.Double(5, 7, 12, 10, 35, 110, Arc2D.OPEN));
            g2.draw(new Arc2D.Double(8, 11, 6, 5, 35, 110, Arc2D.OPEN));
            g2.fill(new Ellipse2D.Double(10, 18, 2.5, 2.5));
        }

        private void paintReports(Graphics2D g2) {
            g2.draw(new Rectangle2D.Double(3, 3, 16, 17));
            g2.draw(new Rectangle2D.Double(6, 12, 2.5, 5));
            g2.draw(new Rectangle2D.Double(10, 8, 2.5, 9));
            g2.draw(new Rectangle2D.Double(14, 5, 2.5, 12));
        }

        private void paintStaff(Graphics2D g2) {
            g2.draw(new Ellipse2D.Double(7, 2, 8, 8));
            g2.draw(new Arc2D.Double(3, 10, 16, 10, 0, 180, Arc2D.OPEN));
            g2.draw(new Rectangle2D.Double(15, 14, 6, 6));
            g2.draw(new Line2D.Double(18, 15.5, 18, 18.5));
            g2.draw(new Line2D.Double(16.5, 17, 19.5, 17));
        }

        private void paintLogout(Graphics2D g2) {
            g2.draw(new Rectangle2D.Double(3, 3, 10, 16));
            g2.draw(new Line2D.Double(9, 11, 20, 11));
            Path2D arrow = new Path2D.Double();
            arrow.moveTo(16, 7);
            arrow.lineTo(20, 11);
            arrow.lineTo(16, 15);
            g2.draw(arrow);
        }
    }
}
