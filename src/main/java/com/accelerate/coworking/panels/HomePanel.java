package com.accelerate.coworking.panels;

import com.accelerate.coworking.AppConstants;
import com.accelerate.coworking.MainJframe;
import com.accelerate.coworking.manager.DashboardManager;
import com.accelerate.coworking.ui.AppTheme;
import com.accelerate.coworking.ui.SwingStyles;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;

/**
 * Dashboard shown after a successful staff login.
 *
 * All summary values, room counts, Wi-Fi counts, client counts, and upcoming
 * booking rows are loaded from MySQL through DashboardManager.
 */
public class HomePanel extends JPanel {

    private static final Color AVAILABLE_COLOR = new Color(0x20, 0xB9, 0x73);
    private static final Color RESERVED_COLOR = AppTheme.ACCENT;
    private static final Color UNAVAILABLE_COLOR = new Color(0xE3, 0x47, 0x32);
    private static final Color CARD_BACKGROUND = AppTheme.SURFACE;
    private static final Color SOFT_BACKGROUND = new Color(0xF9, 0xF9, 0xF9);

    private static final DateTimeFormatter CURRENT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter BOOKING_DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter BOOKING_TIME_FORMAT =
            new DateTimeFormatterBuilder()
                    .parseCaseInsensitive()
                    .appendPattern("hh:mm a")
                    .toFormatter(Locale.ENGLISH);

    private final MainJframe mainFrame;
    private final DashboardManager dashboardManager = new DashboardManager();

    private final JLabel lblCurrentDate = new JLabel();

    private final JLabel lblTodayBookingsValue = new JLabel("0");
    private final JLabel lblTodayBookingsNote = new JLabel("0 pending confirmations");
    private final JLabel lblAvailableRoomsValue = new JLabel("0");
    private final JLabel lblAvailableRoomsNote = new JLabel("Out of 0 rooms");
    private final JLabel lblActiveWifiValue = new JLabel("0");
    private final JLabel lblActiveWifiNote = new JLabel("Maximum 3-hour access");
    private final JLabel lblRegisteredClientsValue = new JLabel("0");
    private final JLabel lblRegisteredClientsNote = new JLabel("0 added this month");

    private final DefaultTableModel upcomingBookingsModel =
            new DefaultTableModel(
                    new String[]{
                        "Booking ID",
                        "Client",
                        "Room",
                        "Date",
                        "Time",
                        "Participants",
                        "Status"
                    },
                    0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }

                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    return columnIndex == 5 ? Integer.class : String.class;
                }
            };

    private final JTable tblUpcomingBookings =
            new JTable(upcomingBookingsModel);
    private final JScrollPane scrUpcomingBookings =
            new JScrollPane(tblUpcomingBookings);

    private final JLabel lblAvailableRoomsCount = new JLabel("0");
    private final JLabel lblReservedRoomsCount = new JLabel("0");
    private final JLabel lblUnavailableRoomsCount = new JLabel("0");

    private final JButton btnViewAllBookings = new JButton("View All");
    private final JButton btnViewRooms = new JButton("View Rooms");
    private final JButton btnNewBooking = new JButton("New Booking");
    private final JButton btnRegisterClient = new JButton("Register Client");
    private final JButton btnViewWifiAccess = new JButton("View Wi-Fi Access");

    private final JLabel lblStatus =
            new JLabel("Dashboard data is ready to load.");

    public HomePanel(MainJframe mainFrame) {
        this.mainFrame = mainFrame;
        initPanel();
        configureActions();
        refreshData();
    }

    private void initPanel() {
        setLayout(new BorderLayout(0, AppTheme.SECTION_GAP));
        setBackground(AppTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                AppTheme.OUTER_MARGIN,
                AppTheme.OUTER_MARGIN,
                AppTheme.OUTER_MARGIN,
                AppTheme.OUTER_MARGIN
        ));

        JPanel topArea = new JPanel();
        topArea.setOpaque(false);
        topArea.setLayout(new BoxLayout(topArea, BoxLayout.Y_AXIS));
        topArea.add(createHeaderPanel());
        topArea.add(Box.createVerticalStrut(12));
        topArea.add(createSummaryCardsPanel());

        add(topArea, BorderLayout.NORTH);
        add(createMainContentPanel(), BorderLayout.CENTER);
        add(createStatusPanel(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        0,
                        0,
                        1,
                        0,
                        AppTheme.BORDER
                ),
                BorderFactory.createEmptyBorder(0, 0, 12, 0)
        ));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Dashboard");
        lblTitle.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 20));
        lblTitle.setForeground(AppTheme.PRIMARY_DARK);

        JLabel lblSubtitle = new JLabel(
                "Overview of bookings, rooms, clients, and Wi-Fi access"
        );
        lblSubtitle.setFont(AppTheme.SUBTITLE_FONT);
        lblSubtitle.setForeground(AppTheme.TEXT_MUTED);

        titlePanel.add(lblTitle);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(lblSubtitle);

        lblCurrentDate.setFont(
                new Font(AppTheme.FONT_FAMILY, Font.BOLD, 12)
        );
        lblCurrentDate.setForeground(AppTheme.PRIMARY);
        lblCurrentDate.setHorizontalAlignment(SwingConstants.RIGHT);

        header.add(titlePanel, BorderLayout.CENTER);
        header.add(lblCurrentDate, BorderLayout.EAST);

        return header;
    }

    private JPanel createSummaryCardsPanel() {
        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(0, 96));

        cards.add(createSummaryCard(
                "Today's Bookings",
                lblTodayBookingsValue,
                lblTodayBookingsNote,
                true
        ));
        cards.add(createSummaryCard(
                "Available Rooms",
                lblAvailableRoomsValue,
                lblAvailableRoomsNote,
                false
        ));
        cards.add(createSummaryCard(
                "Active Wi-Fi Sessions",
                lblActiveWifiValue,
                lblActiveWifiNote,
                false
        ));
        cards.add(createSummaryCard(
                "Registered Clients",
                lblRegisteredClientsValue,
                lblRegisteredClientsNote,
                false
        ));

        return cards;
    }

    private JPanel createSummaryCard(
            String title,
            JLabel valueLabel,
            JLabel noteLabel,
            boolean warningNote
    ) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(CARD_BACKGROUND);
        card.setBorder(createAccentCardBorder());
        card.setMinimumSize(new Dimension(160, 92));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JLabel lblCardTitle = new JLabel(title);
        lblCardTitle.setFont(
                new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 12)
        );
        lblCardTitle.setForeground(AppTheme.TEXT);

        titleRow.add(lblCardTitle, BorderLayout.CENTER);

        JPanel valueRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        valueRow.setOpaque(false);

        valueLabel.setFont(
                new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 24)
        );
        valueLabel.setForeground(AppTheme.PRIMARY_DARK);

        noteLabel.setFont(new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 10));
        noteLabel.setForeground(
                warningNote ? AppTheme.ACCENT : AppTheme.TEXT_MUTED
        );

        valueRow.add(valueLabel);
        valueRow.add(noteLabel);

        card.add(titleRow, BorderLayout.NORTH);
        card.add(valueRow, BorderLayout.CENTER);

        return card;
    }

    private Border createAccentCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0,
                                3,
                                0,
                                0,
                                AppTheme.ACCENT
                        ),
                        BorderFactory.createEmptyBorder(11, 10, 10, 11)
                )
        );
    }

    private JPanel createMainContentPanel() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        gbc.gridx = 0;
        gbc.weightx = 0.74;
        gbc.insets = new Insets(0, 0, 0, 6);
        content.add(createUpcomingBookingsPanel(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.26;
        gbc.insets = new Insets(0, 6, 0, 0);
        JPanel rightColumn = createRightColumn();
        rightColumn.setMinimumSize(new Dimension(230, 0));
        rightColumn.setPreferredSize(new Dimension(255, 0));
        content.add(rightColumn, gbc);

        return content;
    }

    private JPanel createUpcomingBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BACKGROUND);
        panel.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        JPanel header = createSectionHeader(
                "Upcoming Bookings",
                btnViewAllBookings
        );

        configureUpcomingBookingsTable();

        panel.add(header, BorderLayout.NORTH);
        panel.add(scrUpcomingBookings, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSectionHeader(String title, JButton actionButton) {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(SOFT_BACKGROUND);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        0,
                        0,
                        1,
                        0,
                        AppTheme.BORDER
                ),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel label = new JLabel(title);
        label.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 12));
        label.setForeground(AppTheme.PRIMARY_DARK);

        SwingStyles.styleSecondaryButton(actionButton);
        SwingStyles.setButtonWidth(actionButton, 120);
        actionButton.setText(actionButton.getText());
        actionButton.putClientProperty(
                "FlatLaf.style",
                "background: #FFFFFF; foreground: #002452; "
                + "borderColor: #747780; focusedBorderColor: #002452"
        );

        header.add(label, BorderLayout.WEST);
        header.add(actionButton, BorderLayout.EAST);
        return header;
    }

    private void configureUpcomingBookingsTable() {
        SwingStyles.styleTable(tblUpcomingBookings, scrUpcomingBookings);
        tblUpcomingBookings.setRowHeight(42);
        tblUpcomingBookings.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblUpcomingBookings.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION
        );
        tblUpcomingBookings.setFocusable(false);
        tblUpcomingBookings.getTableHeader().setResizingAllowed(true);
        tblUpcomingBookings.getTableHeader().setReorderingAllowed(false);
        tblUpcomingBookings.setDefaultRenderer(
                Object.class,
                new DashboardCellRenderer()
        );
        tblUpcomingBookings.getColumnModel()
                .getColumn(5)
                .setCellRenderer(new CenteredCellRenderer());
        tblUpcomingBookings.getColumnModel()
                .getColumn(6)
                .setCellRenderer(new StatusBadgeRenderer());

        TableColumnModel columns = tblUpcomingBookings.getColumnModel();
        setColumnWidth(columns, 0, 108, 125);
        setColumnWidth(columns, 1, 108, 145);
        setColumnWidth(columns, 2, 78, 105);
        setColumnWidth(columns, 3, 88, 105);
        setColumnWidth(columns, 4, 168, 205);
        setColumnWidth(columns, 5, 78, 90);
        setColumnWidth(columns, 6, 88, 100);

        scrUpcomingBookings.setBorder(null);
        scrUpcomingBookings.getViewport().setBackground(AppTheme.SURFACE);
    }

    private void setColumnWidth(
            TableColumnModel columns,
            int index,
            int preferred,
            int maximum
    ) {
        columns.getColumn(index).setMinWidth(Math.min(preferred, 70));
        columns.getColumn(index).setPreferredWidth(preferred);
        columns.getColumn(index).setMaxWidth(maximum);
    }

    private JPanel createRightColumn() {
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        gbc.gridy = 0;
        gbc.weighty = 0.0;
        gbc.insets = new Insets(0, 0, 10, 0);
        right.add(createRoomStatusPanel(), gbc);

        gbc.gridy = 1;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        right.add(createQuickActionsPanel(), gbc);

        return right;
    }

    private JPanel createRoomStatusPanel() {
        JPanel panel = createRightCardPanel("Room Status");

        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.add(createStatusCountRow(
                AVAILABLE_COLOR,
                "Available",
                lblAvailableRoomsCount
        ));
        rows.add(Box.createVerticalStrut(8));
        rows.add(createStatusCountRow(
                RESERVED_COLOR,
                "Reserved",
                lblReservedRoomsCount
        ));
        rows.add(Box.createVerticalStrut(8));
        rows.add(createStatusCountRow(
                UNAVAILABLE_COLOR,
                "Unavailable",
                lblUnavailableRoomsCount
        ));

        SwingStyles.styleSecondaryButton(btnViewRooms);
        btnViewRooms.setForeground(AppTheme.PRIMARY_DARK);
        btnViewRooms.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, AppTheme.BUTTON_HEIGHT)
        );
        btnViewRooms.putClientProperty(
                "FlatLaf.style",
                "background: #FFFFFF; foreground: #002452; "
                + "borderColor: #747780; focusedBorderColor: #002452"
        );

        panel.add(rows, BorderLayout.CENTER);
        panel.add(btnViewRooms, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createQuickActionsPanel() {
        JPanel panel = createRightCardPanel("Quick Actions");

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));

        styleFullWidthPrimaryButton(btnNewBooking);
        styleFullWidthOutlineButton(btnRegisterClient);
        styleFullWidthOutlineButton(btnViewWifiAccess);

        buttons.add(btnNewBooking);
        buttons.add(Box.createVerticalStrut(8));
        buttons.add(btnRegisterClient);
        buttons.add(Box.createVerticalStrut(8));
        buttons.add(btnViewWifiAccess);
        buttons.add(Box.createVerticalGlue());

        panel.add(buttons, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRightCardPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(CARD_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel label = new JLabel(title);
        label.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 12));
        label.setForeground(AppTheme.PRIMARY_DARK);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        0,
                        0,
                        1,
                        0,
                        AppTheme.BORDER
                ),
                BorderFactory.createEmptyBorder(0, 0, 8, 0)
        ));

        panel.add(label, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createStatusCountRow(
            Color dotColor,
            String labelText,
            JLabel countLabel
    ) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        left.setOpaque(false);

        JLabel dot = new JLabel("●");
        dot.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 13));
        dot.setForeground(dotColor);

        JLabel label = new JLabel(labelText);
        label.setFont(AppTheme.BODY_FONT);
        label.setForeground(AppTheme.TEXT);

        countLabel.setFont(
                new Font(AppTheme.FONT_FAMILY, Font.BOLD, 12)
        );
        countLabel.setForeground(AppTheme.TEXT);
        countLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        left.add(dot);
        left.add(label);
        row.add(left, BorderLayout.CENTER);
        row.add(countLabel, BorderLayout.EAST);
        return row;
    }

    private void styleFullWidthPrimaryButton(JButton button) {
        SwingStyles.stylePrimaryButton(button);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, AppTheme.BUTTON_HEIGHT)
        );
        button.setPreferredSize(
                new Dimension(230, AppTheme.BUTTON_HEIGHT)
        );
    }

    private void styleFullWidthOutlineButton(JButton button) {
        SwingStyles.styleSecondaryButton(button);
        button.setForeground(AppTheme.PRIMARY_DARK);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, AppTheme.BUTTON_HEIGHT)
        );
        button.setPreferredSize(
                new Dimension(230, AppTheme.BUTTON_HEIGHT)
        );
        button.putClientProperty(
                "FlatLaf.style",
                "background: #FFFFFF; foreground: #002452; "
                + "borderColor: #1B3A6B; focusedBorderColor: #002452"
        );
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 1, 0, 0));

        lblStatus.setFont(new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 11));
        lblStatus.setForeground(AppTheme.TEXT_MUTED);
        panel.add(lblStatus, BorderLayout.WEST);
        return panel;
    }

    private void configureActions() {
        btnViewAllBookings.addActionListener(
                event -> navigateTo(AppConstants.CARD_BOOKING_LIST)
        );
        btnViewRooms.addActionListener(
                event -> navigateTo(AppConstants.CARD_ROOM)
        );
        btnNewBooking.addActionListener(
                event -> navigateTo(AppConstants.CARD_NEW_BOOKING)
        );
        btnRegisterClient.addActionListener(
                event -> navigateTo(AppConstants.CARD_CLIENT)
        );
        btnViewWifiAccess.addActionListener(
                event -> navigateTo(AppConstants.CARD_WIFI)
        );

        JButton[] buttons = {
            btnViewAllBookings,
            btnViewRooms,
            btnNewBooking,
            btnRegisterClient,
            btnViewWifiAccess
        };

        for (JButton button : buttons) {
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }

    private void navigateTo(String cardName) {
        if (mainFrame != null) {
            mainFrame.showCard(cardName);
        }
    }

    /**
     * Called by MainJframe whenever the Home card becomes visible.
     */
    public void refreshData() {
        lblCurrentDate.setText(LocalDate.now().format(CURRENT_DATE_FORMAT));

        try {
            DashboardManager.DashboardSnapshot snapshot =
                    dashboardManager.loadDashboard();
            applyDashboardSnapshot(snapshot);
            lblStatus.setText("Dashboard data loaded successfully.");
            lblStatus.setForeground(AppTheme.SUCCESS);
        } catch (SQLException exception) {
            clearDashboardValues();
            lblStatus.setText(
                    "Unable to load dashboard data: "
                    + databaseMessage(exception)
            );
            lblStatus.setForeground(AppTheme.ERROR);
        }
    }

    private void applyDashboardSnapshot(
            DashboardManager.DashboardSnapshot snapshot
    ) {
        lblTodayBookingsValue.setText(
                String.valueOf(snapshot.todayBookings())
        );
        lblTodayBookingsNote.setText(
                pluralize(
                        snapshot.pendingToday(),
                        "pending confirmation",
                        "pending confirmations"
                )
        );

        lblAvailableRoomsValue.setText(
                String.valueOf(snapshot.availableRooms())
        );
        lblAvailableRoomsNote.setText(
                "Out of " + snapshot.totalRooms() + " rooms"
        );

        lblActiveWifiValue.setText(
                String.valueOf(snapshot.activeWifiSessions())
        );
        lblActiveWifiNote.setText("Maximum 3-hour access");

        lblRegisteredClientsValue.setText(
                String.valueOf(snapshot.registeredClients())
        );
        lblRegisteredClientsNote.setText(
                pluralize(
                        snapshot.clientsAddedThisMonth(),
                        "added this month",
                        "added this month"
                )
        );

        lblAvailableRoomsCount.setText(
                String.valueOf(snapshot.availableRooms())
        );
        lblReservedRoomsCount.setText(
                String.valueOf(snapshot.reservedRooms())
        );
        lblUnavailableRoomsCount.setText(
                String.valueOf(snapshot.unavailableRooms())
        );

        upcomingBookingsModel.setRowCount(0);
        for (DashboardManager.UpcomingBooking booking
                : snapshot.upcomingBookings()) {
            upcomingBookingsModel.addRow(new Object[]{
                booking.displayId(),
                booking.clientName(),
                booking.roomName(),
                booking.bookingDate().format(BOOKING_DATE_FORMAT),
                booking.startTime().format(BOOKING_TIME_FORMAT)
                + " - "
                + booking.endTime().format(BOOKING_TIME_FORMAT),
                booking.participants(),
                booking.status()
            });
        }
    }

    private void clearDashboardValues() {
        lblTodayBookingsValue.setText("0");
        lblTodayBookingsNote.setText("0 pending confirmations");
        lblAvailableRoomsValue.setText("0");
        lblAvailableRoomsNote.setText("Out of 0 rooms");
        lblActiveWifiValue.setText("0");
        lblActiveWifiNote.setText("Maximum 3-hour access");
        lblRegisteredClientsValue.setText("0");
        lblRegisteredClientsNote.setText("0 added this month");
        lblAvailableRoomsCount.setText("0");
        lblReservedRoomsCount.setText("0");
        lblUnavailableRoomsCount.setText("0");
        upcomingBookingsModel.setRowCount(0);
    }

    private String pluralize(
            int count,
            String singular,
            String plural
    ) {
        return count + " " + (count == 1 ? singular : plural);
    }

    private String databaseMessage(SQLException exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            return "database error";
        }
        return message;
    }

    private static class DashboardCellRenderer
            extends DefaultTableCellRenderer {

        private DashboardCellRenderer() {
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            setVerticalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
        ) {
            super.getTableCellRendererComponent(
                    table,
                    value,
                    isSelected,
                    hasFocus,
                    row,
                    column
            );
            setFont(AppTheme.BODY_FONT);
            setForeground(AppTheme.TEXT);
            setBackground(
                    isSelected
                            ? table.getSelectionBackground()
                            : AppTheme.SURFACE
            );
            return this;
        }
    }

    private static final class CenteredCellRenderer
            extends DashboardCellRenderer {

        private CenteredCellRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }
    }

    private static final class StatusBadgeRenderer
            implements TableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
        ) {
            String status = value == null ? "" : value.toString();

            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setOpaque(true);
            wrapper.setBackground(
                    isSelected
                            ? table.getSelectionBackground()
                            : AppTheme.SURFACE
            );

            JLabel badge = new JLabel(status, SwingConstants.CENTER);
            badge.setOpaque(true);
            badge.setFont(
                    new Font(AppTheme.FONT_FAMILY, Font.BOLD, 10)
            );
            badge.setBorder(BorderFactory.createEmptyBorder(3, 7, 3, 7));

            switch (status.toLowerCase(Locale.ENGLISH)) {
                case "confirmed" -> {
                    badge.setBackground(AppTheme.PRIMARY);
                    badge.setForeground(Color.WHITE);
                }
                case "pending" -> {
                    badge.setBackground(AppTheme.ACCENT);
                    badge.setForeground(Color.WHITE);
                }
                case "cancelled" -> {
                    badge.setBackground(AppTheme.ERROR);
                    badge.setForeground(Color.WHITE);
                }
                case "completed" -> {
                    badge.setBackground(AppTheme.COMPLETED_BG);
                    badge.setForeground(AppTheme.COMPLETED_FG);
                }
                default -> {
                    badge.setBackground(AppTheme.DISABLED_BACKGROUND);
                    badge.setForeground(AppTheme.TEXT_MUTED);
                }
            }

            wrapper.add(badge);
            return wrapper;
        }
    }
}
