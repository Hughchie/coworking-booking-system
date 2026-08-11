package com.accelerate.coworking.panels;

import com.accelerate.coworking.MainJframe;
import com.accelerate.coworking.manager.BookingListManager;
import com.accelerate.coworking.manager.BookingListManager.ActionResult;
import com.accelerate.coworking.manager.BookingListManager.BookingRecord;
import com.accelerate.coworking.manager.BookingListManager.RoomOption;
import com.accelerate.coworking.ui.AppTheme;
import com.accelerate.coworking.ui.SwingStyles;
import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.TimePicker;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;

/**
 * MySQL-backed Booking Management screen.
 *
 * Supports search, status/date filtering, daily/weekly/monthly views, booking
 * modification with capacity/conflict revalidation, status actions, and
 * hand-off of eligible Confirmed bookings to WifiAccessPanel.
 */
public class BookingListPanel extends JPanel {

    private static final String RECORDS_EMPTY_CARD = "records-empty";
    private static final String RECORDS_TABLE_CARD = "records-table";
    private static final String DETAILS_EMPTY_CARD = "details-empty";
    private static final String DETAILS_VALUE_CARD = "details-values";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a");
    private static final DateTimeFormatter CREATED_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final MainJframe mainFrame;
    private final BookingListManager bookingManager =
            new BookingListManager();

    private final JLabel lblTitle = new JLabel("Booking Management");
    private final JLabel lblSubtitle = new JLabel(
            "View, filter, confirm, modify, and cancel room reservations."
    );

    private final JTextField txtSearch = new JTextField();
    private final JComboBox<String> cboStatusFilter = new JComboBox<>(
            new String[]{
                "All Statuses",
                "Pending",
                "Confirmed",
                "Cancelled",
                "Completed"
            }
    );
    private final JComboBox<String> cboViewMode = new JComboBox<>(
            new String[]{
                "All Records",
                "Daily",
                "Weekly",
                "Monthly",
                "Custom Range"
            }
    );
    private final DatePicker dateFrom = new DatePicker();
    private final DatePicker dateTo = new DatePicker();
    private final JButton btnApplyFilters = new JButton("Apply Filters");
    private final JButton btnClearFilters = new JButton("Clear");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JLabel lblTotal = new JLabel("Total: 0");

    private final DefaultTableModel bookingTableModel =
            new DefaultTableModel(
                    new String[]{
                        "Booking ID",
                        "Client",
                        "Room",
                        "Date",
                        "Start Time",
                        "End Time",
                        "Participants",
                        "Status",
                        "Created By"
                    },
                    0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable tblBookings = new JTable(bookingTableModel);
    private final JScrollPane scrBookings = new JScrollPane(tblBookings);
    private final CardLayout recordsCardLayout = new CardLayout();
    private final JPanel pnlRecordsContent = new JPanel(recordsCardLayout);
    private final JLabel lblRecordsEmpty = new JLabel(
            "No records found.",
            SwingConstants.CENTER
    );

    private final CardLayout detailsCardLayout = new CardLayout();
    private final JPanel pnlDetailsContent = new JPanel(detailsCardLayout);
    private final JLabel lblDetailsEmpty = new JLabel(
            "Select a booking record to view its details.",
            SwingConstants.CENTER
    );

    private final JLabel lblBookingIdValue = new JLabel("-");
    private final JLabel lblClientValue = new JLabel("-");
    private final JLabel lblContactValue = new JLabel("-");
    private final JLabel lblRoomValue = new JLabel("-");
    private final JLabel lblRoomTypeValue = new JLabel("-");
    private final JLabel lblRoomCapacityValue = new JLabel("-");

    private final JLabel lblDateValue = new JLabel("-");
    private final JLabel lblStartValue = new JLabel("-");
    private final JLabel lblEndValue = new JLabel("-");
    private final JLabel lblParticipantsValue = new JLabel("-");
    private final JLabel lblBookingStatusValue = new JLabel("-");
    private final JLabel lblCreatedByValue = new JLabel("-");
    private final JLabel lblCreatedValue = new JLabel("-");

    private final JButton btnModify = new JButton("Modify Booking");
    private final JButton btnConfirm = new JButton("Confirm Booking");
    private final JButton btnCancel = new JButton("Cancel Booking");
    private final JButton btnComplete = new JButton("Mark Completed");
    private final JButton btnGenerateWifi = new JButton("Generate Wi-Fi");

    private final JLabel lblStatus = new JLabel(
            "Ready. Select a booking record to review or manage."
    );

    private final List<BookingRecord> currentRecords = new ArrayList<>();
    private BookingRecord selectedBooking;
    private boolean loadingBookings;
    private boolean updatingViewMode;

    public BookingListPanel(MainJframe mainFrame) {
        this.mainFrame = mainFrame;
        initializePanel();
        configureEvents();
        loadBookings(false);
    }

    private void initializePanel() {
        setLayout(new BorderLayout(0, AppTheme.SECTION_GAP));
        setBackground(AppTheme.BACKGROUND);
        setBorder(new EmptyBorder(
                8,
                AppTheme.OUTER_MARGIN,
                10,
                AppTheme.OUTER_MARGIN
        ));

        add(createPageHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);

        configureControls();
        configureTable();
        clearDetails();
        updateActionStates();
    }

    private JPanel createPageHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        SwingStyles.styleTitle(lblTitle);
        SwingStyles.styleSubtitle(lblSubtitle);

        header.add(lblTitle);
        header.add(Box.createVerticalStrut(3));
        header.add(lblSubtitle);
        return header;
    }

    private JPanel createMainContent() {
        JPanel main = new JPanel(new GridBagLayout());
        main.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        gbc.gridy = 0;
        gbc.weighty = 0.62;
        gbc.insets = new Insets(0, 0, AppTheme.SECTION_GAP / 2, 0);
        main.add(createBookingRecordsCard(), gbc);

        gbc.gridy = 1;
        gbc.weighty = 0.38;
        gbc.insets = new Insets(AppTheme.SECTION_GAP / 2, 0, 0, 0);
        main.add(createSelectedBookingCard(), gbc);

        return main;
    }

    private JPanel createBookingRecordsCard() {
        JPanel card = createCardWithRightLabel("Booking Records", lblTotal);

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setBackground(AppTheme.SURFACE);
        body.setBorder(new EmptyBorder(10, 10, 10, 10));
        body.add(createFilterRow(), BorderLayout.NORTH);

        JPanel emptyPanel = new JPanel(new GridBagLayout());
        emptyPanel.setBackground(AppTheme.SURFACE);
        lblRecordsEmpty.setFont(AppTheme.BODY_FONT.deriveFont(Font.ITALIC));
        lblRecordsEmpty.setForeground(AppTheme.TEXT_MUTED);
        emptyPanel.add(lblRecordsEmpty);

        pnlRecordsContent.setOpaque(false);
        pnlRecordsContent.add(emptyPanel, RECORDS_EMPTY_CARD);
        pnlRecordsContent.add(scrBookings, RECORDS_TABLE_CARD);
        body.add(pnlRecordsContent, BorderLayout.CENTER);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createFilterRow() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);

        txtSearch.putClientProperty(
                "JTextField.placeholderText",
                "Search client, room, or booking ID"
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.SOUTH;
        gbc.insets = new Insets(0, 0, 0, 8);

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        row.add(createFilterField("Search", txtSearch, 205), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0;
        row.add(createFilterField("Status", cboStatusFilter, 125), gbc);

        gbc.gridx = 2;
        row.add(createFilterField("View", cboViewMode, 120), gbc);

        gbc.gridx = 3;
        row.add(createFilterField("From", dateFrom, 135), gbc);

        gbc.gridx = 4;
        row.add(createFilterField("To", dateTo, 135), gbc);

        gbc.gridx = 5;
        btnApplyFilters.setPreferredSize(new Dimension(112, 35));
        row.add(btnApplyFilters, gbc);

        gbc.gridx = 6;
        btnClearFilters.setPreferredSize(new Dimension(78, 35));
        row.add(btnClearFilters, gbc);

        gbc.gridx = 7;
        gbc.insets = new Insets(0, 0, 0, 0);
        btnRefresh.setPreferredSize(new Dimension(82, 35));
        row.add(btnRefresh, gbc);

        return row;
    }

    private JPanel createFilterField(
            String labelText,
            JComponent control,
            int width
    ) {
        JPanel field = new JPanel();
        field.setOpaque(false);
        field.setLayout(new BoxLayout(field, BoxLayout.Y_AXIS));

        JLabel label = new JLabel(labelText);
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(10f));
        label.setForeground(AppTheme.PRIMARY_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        Dimension fieldSize = new Dimension(width, 53);
        field.setPreferredSize(fieldSize);
        field.setMinimumSize(fieldSize);
        field.setMaximumSize(fieldSize);

        Dimension controlSize = new Dimension(width, 35);
        control.setPreferredSize(controlSize);
        control.setMinimumSize(controlSize);
        control.setMaximumSize(controlSize);
        control.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.add(label);
        field.add(Box.createVerticalStrut(4));
        field.add(control);
        return field;
    }

    private JPanel createSelectedBookingCard() {
        JPanel card = createCard("Selected Booking Details");

        JPanel emptyPanel = new JPanel(new GridBagLayout());
        emptyPanel.setBackground(AppTheme.BACKGROUND);
        lblDetailsEmpty.setFont(AppTheme.BODY_FONT);
        lblDetailsEmpty.setForeground(AppTheme.TEXT_MUTED);
        emptyPanel.add(lblDetailsEmpty);

        JPanel detailValues = new JPanel(new GridLayout(1, 2, 12, 0));
        detailValues.setBackground(AppTheme.BACKGROUND);
        detailValues.setBorder(new EmptyBorder(10, 10, 10, 10));
        detailValues.add(createDetailGroup(
                "Booking Information",
                new String[]{
                    "Booking ID:",
                    "Client:",
                    "Contact Number:",
                    "Room:",
                    "Room Type:",
                    "Room Capacity:"
                },
                new JLabel[]{
                    lblBookingIdValue,
                    lblClientValue,
                    lblContactValue,
                    lblRoomValue,
                    lblRoomTypeValue,
                    lblRoomCapacityValue
                }
        ));
        detailValues.add(createDetailGroup(
                "Schedule Information",
                new String[]{
                    "Booking Date:",
                    "Start Time:",
                    "End Time:",
                    "Participants:",
                    "Status:",
                    "Created By:",
                    "Created Date:"
                },
                new JLabel[]{
                    lblDateValue,
                    lblStartValue,
                    lblEndValue,
                    lblParticipantsValue,
                    lblBookingStatusValue,
                    lblCreatedByValue,
                    lblCreatedValue
                }
        ));

        pnlDetailsContent.setOpaque(false);
        pnlDetailsContent.add(emptyPanel, DETAILS_EMPTY_CARD);
        pnlDetailsContent.add(detailValues, DETAILS_VALUE_CARD);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(AppTheme.SURFACE);
        actions.setBorder(new EmptyBorder(10, 10, 10, 10));
        actions.add(btnModify);
        actions.add(btnConfirm);
        actions.add(btnCancel);
        actions.add(btnComplete);
        actions.add(btnGenerateWifi);

        card.add(pnlDetailsContent, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createDetailGroup(
            String title,
            String[] labels,
            JLabel[] values
    ) {
        JPanel group = new JPanel(new BorderLayout(0, 8));
        group.setBackground(AppTheme.SURFACE);
        group.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        JLabel heading = new JLabel(title);
        heading.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(11f));
        heading.setForeground(AppTheme.PRIMARY_DARK);
        heading.setBorder(new EmptyBorder(8, 10, 6, 10));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        grid.setBorder(new EmptyBorder(0, 10, 8, 10));

        for (int row = 0; row < labels.length; row++) {
            JLabel label = new JLabel(labels[row], SwingConstants.RIGHT);
            label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(10.5f));
            label.setForeground(AppTheme.TEXT_MUTED);

            values[row].setFont(AppTheme.BODY_FONT.deriveFont(10.5f));
            values[row].setForeground(AppTheme.TEXT);

            GridBagConstraints labelGbc = new GridBagConstraints();
            labelGbc.gridx = 0;
            labelGbc.gridy = row;
            labelGbc.weightx = 0;
            labelGbc.anchor = GridBagConstraints.EAST;
            labelGbc.insets = new Insets(2, 0, 2, 8);
            grid.add(label, labelGbc);

            GridBagConstraints valueGbc = new GridBagConstraints();
            valueGbc.gridx = 1;
            valueGbc.gridy = row;
            valueGbc.weightx = 1.0;
            valueGbc.fill = GridBagConstraints.HORIZONTAL;
            valueGbc.anchor = GridBagConstraints.WEST;
            valueGbc.insets = new Insets(2, 0, 2, 0);
            grid.add(values[row], valueGbc);
        }

        group.add(heading, BorderLayout.NORTH);
        group.add(grid, BorderLayout.CENTER);
        return group;
    }

    private JPanel createStatusBar() {
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        statusPanel.setOpaque(false);
        statusPanel.setBorder(BorderFactory.createMatteBorder(
                1, 0, 0, 0, AppTheme.BORDER
        ));

        SwingStyles.styleStatusLabel(lblStatus);
        lblStatus.setIcon(null);
        statusPanel.add(lblStatus);
        return statusPanel;
    }

    private JPanel createCard(String title) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(AppTheme.SURFACE);
        card.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BACKGROUND);
        header.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel label = new JLabel(title);
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(12f));
        label.setForeground(AppTheme.PRIMARY_DARK);
        header.add(label, BorderLayout.WEST);
        card.add(header, BorderLayout.NORTH);
        return card;
    }

    private JPanel createCardWithRightLabel(String title, JLabel rightLabel) {
        JPanel card = createCard(title);
        JPanel header = (JPanel) card.getComponent(0);
        rightLabel.setFont(AppTheme.STATUS_FONT.deriveFont(11f));
        rightLabel.setForeground(AppTheme.TEXT_MUTED);
        header.add(rightLabel, BorderLayout.EAST);
        return card;
    }

    private void configureControls() {
        SwingStyles.styleInput(txtSearch);
        SwingStyles.styleInput(cboStatusFilter);
        SwingStyles.styleInput(cboViewMode);
        cboStatusFilter.setPrototypeDisplayValue("All Statuses");
        cboViewMode.setPrototypeDisplayValue("Custom Range");

        styleDatePicker(dateFrom, "Choose start date");
        styleDatePicker(dateTo, "Choose end date");

        SwingStyles.stylePrimaryButton(btnApplyFilters);
        SwingStyles.styleSecondaryButton(btnClearFilters);
        SwingStyles.styleSecondaryButton(btnRefresh);
        SwingStyles.styleSecondaryButton(btnModify);
        SwingStyles.stylePrimaryButton(btnConfirm);
        SwingStyles.styleDangerButton(btnCancel);
        SwingStyles.styleAccentButton(btnComplete);
        SwingStyles.stylePrimaryButton(btnGenerateWifi);

        btnRefresh.setIcon(null);
        btnRefresh.setText("Refresh");

        JButton[] actions = {
            btnModify,
            btnConfirm,
            btnCancel,
            btnComplete,
            btnGenerateWifi
        };
        for (JButton button : actions) {
            button.setPreferredSize(new Dimension(124, 35));
        }
    }

    private void styleDatePicker(DatePicker picker, String toolTip) {
        picker.setOpaque(false);
        picker.getSettings().setFormatForDatesCommonEra("dd/MM/uuuu");
        picker.getComponentDateTextField().setFont(AppTheme.BODY_FONT);
        picker.getComponentToggleCalendarButton().setFocusable(false);
        picker.getComponentToggleCalendarButton().setToolTipText(toolTip);
    }

    private void styleTimePicker(TimePicker picker, String toolTip) {
        picker.setOpaque(false);
        picker.setPreferredSize(new Dimension(160, AppTheme.CONTROL_HEIGHT));
        picker.getComponentTimeTextField().setFont(AppTheme.BODY_FONT);
        picker.getComponentToggleTimeMenuButton().setFocusable(false);
        picker.getComponentToggleTimeMenuButton().setToolTipText(toolTip);
    }

    private void configureTable() {
        SwingStyles.styleTable(tblBookings, scrBookings);
        tblBookings.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // Keep the first eight columns compact and let Created By use the
        // remaining table width instead of leaving a blank area.
        tblBookings.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        TableColumnModel columns = tblBookings.getColumnModel();
        int[] widths = {108, 155, 135, 95, 82, 82, 88, 94, 170};
        for (int i = 0; i < widths.length; i++) {
            columns.getColumn(i).setPreferredWidth(widths[i]);
        }

        columns.getColumn(6).setCellRenderer(new CenterRenderer());
        columns.getColumn(7).setCellRenderer(new StatusBadgeRenderer());
        columns.getColumn(8).setMinWidth(145);
        scrBookings.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
    }

    private void configureEvents() {
        DocumentListener filterListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                clearFilterError();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                clearFilterError();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                clearFilterError();
            }
        };

        txtSearch.getDocument().addDocumentListener(filterListener);
        cboViewMode.addActionListener(event -> updateDateRangeForView());

        btnApplyFilters.addActionListener(event -> loadBookings(true));
        txtSearch.addActionListener(event -> loadBookings(true));
        btnClearFilters.addActionListener(event -> clearFilters());
        btnRefresh.addActionListener(event -> refreshTableView());

        tblBookings.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting() || loadingBookings) {
                return;
            }

            if (tblBookings.getSelectedRow() >= 0) {
                loadSelectedBooking();
            } else {
                clearDetails();
            }
        });

        tblBookings.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getButton() != MouseEvent.BUTTON1
                        || event.getClickCount() != 2
                        || loadingBookings) {
                    return;
                }

                int row = tblBookings.rowAtPoint(event.getPoint());
                if (row < 0) {
                    return;
                }

                tblBookings.setRowSelectionInterval(row, row);
                loadSelectedBooking();

                if (btnModify.isEnabled()) {
                    modifySelectedBooking();
                } else {
                    SwingStyles.showStatus(
                            lblStatus,
                            "This booking cannot be modified in its current state."
                    );
                }
            }
        });

        btnModify.addActionListener(event -> modifySelectedBooking());
        btnConfirm.addActionListener(event -> confirmSelectedBooking());
        btnCancel.addActionListener(event -> cancelSelectedBooking());
        btnComplete.addActionListener(event -> completeSelectedBooking());
        btnGenerateWifi.addActionListener(event -> generateWifiForBooking());
    }

    private void updateDateRangeForView() {
        if (updatingViewMode) {
            return;
        }

        String mode = String.valueOf(cboViewMode.getSelectedItem());
        LocalDate anchor = dateFrom.getDate();
        if (anchor == null) {
            anchor = LocalDate.now();
        }

        updatingViewMode = true;
        try {
            switch (mode) {
                case "All Records" -> {
                    dateFrom.clear();
                    dateTo.clear();
                }
                case "Daily" -> {
                    dateFrom.setDate(anchor);
                    dateTo.setDate(anchor);
                }
                case "Weekly" -> {
                    LocalDate monday = anchor.with(
                            TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
                    );
                    dateFrom.setDate(monday);
                    dateTo.setDate(monday.plusDays(6));
                }
                case "Monthly" -> {
                    dateFrom.setDate(anchor.withDayOfMonth(1));
                    dateTo.setDate(anchor.with(
                            TemporalAdjusters.lastDayOfMonth()
                    ));
                }
                case "Custom Range" -> {
                    // Staff chooses both dates manually.
                }
                default -> {
                }
            }
        } finally {
            updatingViewMode = false;
        }
    }

    private void clearFilterError() {
        if (lblStatus.getForeground().equals(AppTheme.ERROR)) {
            SwingStyles.showStatus(lblStatus, "Ready to apply booking filters.");
        }
    }

    private boolean validateFilterRange() {
        LocalDate from = dateFrom.getDate();
        LocalDate to = dateTo.getDate();

        if ((from == null) != (to == null)) {
            SwingStyles.showError(
                    lblStatus,
                    "Select both From and To dates, or clear both dates."
            );
            return false;
        }
        if (from != null && to.isBefore(from)) {
            SwingStyles.showError(
                    lblStatus,
                    "End date cannot be earlier than start date."
            );
            return false;
        }
        return true;
    }

    private void loadBookings(boolean showMessage) {
        if (!validateFilterRange()) {
            return;
        }

        loadingBookings = true;
        try {
            tblBookings.clearSelection();
            selectedBooking = null;

            List<BookingRecord> records = bookingManager.findBookings(
                    txtSearch.getText(),
                    String.valueOf(cboStatusFilter.getSelectedItem()),
                    dateFrom.getDate(),
                    dateTo.getDate()
            );

            currentRecords.clear();
            currentRecords.addAll(records);
            bookingTableModel.setRowCount(0);

            for (BookingRecord record : currentRecords) {
                bookingTableModel.addRow(new Object[]{
                    record.displayId(),
                    record.clientName(),
                    record.roomName(),
                    DATE_FORMAT.format(record.bookingDate()),
                    TIME_FORMAT.format(record.startTime()),
                    TIME_FORMAT.format(record.endTime()),
                    record.participants(),
                    record.status(),
                    record.createdBy()
                });
            }

            lblTotal.setText("Total: " + currentRecords.size());
            recordsCardLayout.show(
                    pnlRecordsContent,
                    currentRecords.isEmpty()
                            ? RECORDS_EMPTY_CARD
                            : RECORDS_TABLE_CARD
            );

            if (showMessage) {
                if (currentRecords.isEmpty()) {
                    SwingStyles.showStatus(
                            lblStatus,
                            "No matching bookings found."
                    );
                } else {
                    SwingStyles.showStatus(
                            lblStatus,
                            currentRecords.size()
                            + " booking record(s) loaded."
                    );
                }
            }
        } catch (SQLException exception) {
            showDatabaseError("Unable to load booking records.", exception);
        } finally {
            ListSelectionModel selectionModel =
                    tblBookings.getSelectionModel();
            selectionModel.clearSelection();
            selectionModel.setAnchorSelectionIndex(-1);
            selectionModel.setLeadSelectionIndex(-1);

            clearDetails();
            loadingBookings = false;
        }
    }

    private void clearFilters() {
        updatingViewMode = true;
        try {
            txtSearch.setText("");
            cboStatusFilter.setSelectedItem("All Statuses");
            cboViewMode.setSelectedItem("All Records");
            dateFrom.clear();
            dateTo.clear();
        } finally {
            updatingViewMode = false;
        }
        loadBookings(false);
        SwingStyles.showStatus(lblStatus, "Booking filters cleared.");
    }

    private void refreshTableView() {
        loadBookings(false);
        SwingStyles.showStatus(lblStatus, "Booking records refreshed.");
    }

    private void loadSelectedBooking() {
        int viewRow = tblBookings.getSelectedRow();
        if (viewRow < 0) {
            clearDetails();
            return;
        }

        int modelRow = tblBookings.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= currentRecords.size()) {
            clearDetails();
            return;
        }

        selectedBooking = currentRecords.get(modelRow);

        lblBookingIdValue.setText(selectedBooking.displayId());
        lblClientValue.setText(selectedBooking.clientName());
        lblContactValue.setText(selectedBooking.contactNumber());
        lblRoomValue.setText(selectedBooking.roomName());
        lblRoomTypeValue.setText(selectedBooking.roomType());
        lblRoomCapacityValue.setText(
                selectedBooking.roomCapacity() + " participant(s)"
        );

        lblDateValue.setText(DATE_FORMAT.format(selectedBooking.bookingDate()));
        lblStartValue.setText(TIME_FORMAT.format(selectedBooking.startTime()));
        lblEndValue.setText(TIME_FORMAT.format(selectedBooking.endTime()));
        lblParticipantsValue.setText(
                String.valueOf(selectedBooking.participants())
        );
        lblBookingStatusValue.setText(selectedBooking.status());
        lblCreatedByValue.setText(selectedBooking.createdBy());
        lblCreatedValue.setText(
                CREATED_FORMAT.format(selectedBooking.createdAt())
        );

        detailsCardLayout.show(pnlDetailsContent, DETAILS_VALUE_CARD);
        pnlDetailsContent.revalidate();
        pnlDetailsContent.repaint();
        updateActionStates();
        SwingStyles.showStatus(
                lblStatus,
                "Selected booking: " + selectedBooking.displayId() + "."
        );
    }

    private void clearDetails() {
        selectedBooking = null;
        detailsCardLayout.show(pnlDetailsContent, DETAILS_EMPTY_CARD);
        pnlDetailsContent.revalidate();
        pnlDetailsContent.repaint();
        updateActionStates();
    }

    private void modifySelectedBooking() {
        if (selectedBooking == null || !canManageBookings()) {
            return;
        }

        try {
            List<RoomOption> rooms = bookingManager.findRooms();
            if (rooms.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "No room records are available.",
                        "Modify Booking",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            JComboBox<RoomOption> cboRoom = new JComboBox<>(
                    rooms.toArray(RoomOption[]::new)
            );
            DatePicker editDate = new DatePicker();
            TimePicker editStart = new TimePicker();
            TimePicker editEnd = new TimePicker();
            JTextField txtParticipants = new JTextField(
                    String.valueOf(selectedBooking.participants())
            );
            JLabel lblRoomInfo = new JLabel(" ");

            editDate.getSettings().setFormatForDatesCommonEra("dd/MM/uuuu");
            styleDatePicker(editDate, "Choose booking date");
            styleTimePicker(editStart, "Choose start time");
            styleTimePicker(editEnd, "Choose end time");
            SwingStyles.styleInput(cboRoom);
            SwingStyles.styleInput(txtParticipants);

            editDate.setDate(selectedBooking.bookingDate());
            editStart.setTime(selectedBooking.startTime());
            editEnd.setTime(selectedBooking.endTime());

            for (int index = 0; index < cboRoom.getItemCount(); index++) {
                RoomOption room = cboRoom.getItemAt(index);
                if (room.roomId() == selectedBooking.roomId()) {
                    cboRoom.setSelectedIndex(index);
                    break;
                }
            }

            Runnable updateRoomInfo = () -> {
                RoomOption room = (RoomOption) cboRoom.getSelectedItem();
                if (room == null) {
                    lblRoomInfo.setText(" ");
                    return;
                }
                lblRoomInfo.setText(
                        "Capacity: " + room.capacity()
                        + " | Status: " + room.status()
                );
                lblRoomInfo.setForeground(
                        "Maintenance".equalsIgnoreCase(room.status())
                                ? AppTheme.ERROR
                                : AppTheme.TEXT_MUTED
                );
            };
            cboRoom.addActionListener(event -> updateRoomInfo.run());
            updateRoomInfo.run();

            JPanel form = new JPanel(new GridBagLayout());
            form.setBorder(new EmptyBorder(8, 8, 8, 8));
            addDialogRow(form, 0, "Client:", new JLabel(
                    selectedBooking.clientName()
            ));
            addDialogRow(form, 1, "Room:", cboRoom);
            addDialogRow(form, 2, "Room Details:", lblRoomInfo);
            addDialogRow(form, 3, "Booking Date:", editDate);
            addDialogRow(form, 4, "Start Time:", editStart);
            addDialogRow(form, 5, "End Time:", editEnd);
            addDialogRow(form, 6, "Participants:", txtParticipants);

            while (true) {
                int choice = JOptionPane.showConfirmDialog(
                        this,
                        form,
                        "Modify " + selectedBooking.displayId(),
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );

                if (choice != JOptionPane.OK_OPTION) {
                    return;
                }

                RoomOption room = (RoomOption) cboRoom.getSelectedItem();
                LocalDate bookingDate = editDate.getDate();
                LocalTime startTime = editStart.getTime();
                LocalTime endTime = editEnd.getTime();
                int participants;

                try {
                    participants = Integer.parseInt(
                            txtParticipants.getText().trim()
                    );
                } catch (NumberFormatException exception) {
                    showModifyWarning("Participants must be a positive whole number.");
                    continue;
                }

                if (room == null
                        || bookingDate == null
                        || startTime == null
                        || endTime == null) {
                    showModifyWarning("Complete all booking fields.");
                    continue;
                }
                if (participants <= 0) {
                    showModifyWarning("Participants must be greater than zero.");
                    continue;
                }
                if (!endTime.isAfter(startTime)) {
                    showModifyWarning("End time must be later than start time.");
                    continue;
                }

                ActionResult result = bookingManager.updateBooking(
                        selectedBooking.bookingId(),
                        room.roomId(),
                        bookingDate,
                        startTime,
                        endTime,
                        participants
                );

                if (!result.success()) {
                    showModifyWarning(result.message());
                    continue;
                }

                loadBookings(false);
                SwingStyles.showSuccess(lblStatus, result.message());
                return;
            }
        } catch (SQLException exception) {
            showDatabaseError("Unable to modify the booking.", exception);
        }
    }

    private void addDialogRow(
            JPanel panel,
            int row,
            String labelText,
            Component component
    ) {
        JLabel label = new JLabel(labelText, SwingConstants.RIGHT);
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(11f));
        label.setForeground(AppTheme.PRIMARY_DARK);

        GridBagConstraints labelGbc = new GridBagConstraints();
        labelGbc.gridx = 0;
        labelGbc.gridy = row;
        labelGbc.anchor = GridBagConstraints.EAST;
        labelGbc.insets = new Insets(5, 0, 5, 10);
        panel.add(label, labelGbc);

        GridBagConstraints valueGbc = new GridBagConstraints();
        valueGbc.gridx = 1;
        valueGbc.gridy = row;
        valueGbc.weightx = 1.0;
        valueGbc.fill = GridBagConstraints.HORIZONTAL;
        valueGbc.insets = new Insets(5, 0, 5, 0);
        panel.add(component, valueGbc);
    }

    private void showModifyWarning(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Booking Update Not Saved",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void confirmSelectedBooking() {
        if (selectedBooking == null || !canManageBookings()) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Confirm " + selectedBooking.displayId() + "?\n"
                + "The room schedule will be checked again.",
                "Confirm Booking",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (answer == JOptionPane.YES_OPTION) {
            runAction(() -> bookingManager.confirmBooking(
                    selectedBooking.bookingId()
            ));
        }
    }

    private void cancelSelectedBooking() {
        if (selectedBooking == null || !canManageBookings()) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Cancel " + selectedBooking.displayId() + "?\n"
                + "The record will remain in booking history.",
                "Cancel Booking",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (answer == JOptionPane.YES_OPTION) {
            runAction(() -> bookingManager.cancelBooking(
                    selectedBooking.bookingId()
            ));
        }
    }

    private void completeSelectedBooking() {
        if (selectedBooking == null || !canManageBookings()) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Mark " + selectedBooking.displayId() + " as Completed?",
                "Mark Booking Completed",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (answer == JOptionPane.YES_OPTION) {
            runAction(() -> bookingManager.completeBooking(
                    selectedBooking.bookingId()
            ));
        }
    }

    private void generateWifiForBooking() {
        if (selectedBooking == null || !canManageWifi()) {
            return;
        }
        if (!"Confirmed".equalsIgnoreCase(selectedBooking.status())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only Confirmed bookings can be used for Wi-Fi access.",
                    "Wi-Fi Access Not Available",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        mainFrame.goToWifiAccess(selectedBooking.bookingId());
    }

    private void runAction(DatabaseAction action) {
        try {
            ActionResult result = action.run();
            if (!result.success()) {
                JOptionPane.showMessageDialog(
                        this,
                        result.message(),
                        "Booking Action Not Completed",
                        JOptionPane.WARNING_MESSAGE
                );
                SwingStyles.showError(lblStatus, result.message());
                loadBookings(false);
                return;
            }

            loadBookings(false);
            SwingStyles.showSuccess(lblStatus, result.message());
        } catch (SQLException exception) {
            showDatabaseError("Unable to update the booking.", exception);
        }
    }

    private void updateActionStates() {
        boolean hasSelection = selectedBooking != null;
        String status = hasSelection ? selectedBooking.status() : "";
        boolean managesBookings = canManageBookings();
        boolean managesWifi = canManageWifi();
        boolean editable = hasSelection
                && managesBookings
                && ("Pending".equalsIgnoreCase(status)
                || "Confirmed".equalsIgnoreCase(status))
                && !selectedBooking.isPast();

        btnModify.setEnabled(editable);
        btnConfirm.setEnabled(
                hasSelection
                && managesBookings
                && "Pending".equalsIgnoreCase(status)
        );
        btnCancel.setEnabled(
                hasSelection
                && managesBookings
                && ("Pending".equalsIgnoreCase(status)
                || "Confirmed".equalsIgnoreCase(status))
        );
        btnComplete.setEnabled(
                hasSelection
                && managesBookings
                && "Confirmed".equalsIgnoreCase(status)
                && selectedBooking.isPast()
        );
        btnGenerateWifi.setEnabled(
                hasSelection
                && managesWifi
                && "Confirmed".equalsIgnoreCase(status)
                && !selectedBooking.isPast()
        );
    }

    private boolean canManageBookings() {
        String role = currentRole();
        return role.equals("ADMIN")
                || role.equals("FRONT_DESK")
                || role.equals("BOOKING_STAFF");
    }

    private boolean canManageWifi() {
        String role = currentRole();
        return role.equals("ADMIN")
                || role.equals("FRONT_DESK")
                || role.equals("AUTHORIZED_PERSONNEL");
    }

    private String currentRole() {
        if (mainFrame == null || mainFrame.getCurrentUserRole() == null) {
            return "";
        }
        return mainFrame.getCurrentUserRole()
                .trim()
                .toUpperCase(Locale.ENGLISH);
    }

    private void showDatabaseError(String message, SQLException exception) {
        JOptionPane.showMessageDialog(
                this,
                message + "\n" + exception.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
        SwingStyles.showError(lblStatus, message);
    }

    public void refreshData() {
        loadBookings(false);
    }

    @FunctionalInterface
    private interface DatabaseAction {
        ActionResult run() throws SQLException;
    }

    private static final class CenterRenderer
            extends javax.swing.table.DefaultTableCellRenderer {

        private CenterRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }
    }

    private static final class StatusBadgeRenderer
            extends JPanel implements TableCellRenderer {

        private final JLabel badge = new JLabel("", SwingConstants.CENTER);

        private StatusBadgeRenderer() {
            super(new FlowLayout(FlowLayout.CENTER, 0, 5));
            setOpaque(true);
            badge.setOpaque(true);
            badge.setFont(AppTheme.BODY_FONT.deriveFont(Font.BOLD, 10f));
            badge.setBorder(new EmptyBorder(3, 8, 3, 8));
            add(badge);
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
            String status = value == null ? "" : value.toString();
            badge.setText(status);
            setBackground(isSelected
                    ? table.getSelectionBackground()
                    : table.getBackground());

            switch (status) {
                case "Pending" -> {
                    badge.setBackground(AppTheme.PENDING_BG);
                    badge.setForeground(AppTheme.PENDING_FG);
                }
                case "Confirmed" -> {
                    badge.setBackground(AppTheme.CONFIRMED_BG);
                    badge.setForeground(AppTheme.CONFIRMED_FG);
                }
                case "Cancelled" -> {
                    badge.setBackground(AppTheme.CANCELLED_BG);
                    badge.setForeground(AppTheme.CANCELLED_FG);
                }
                case "Completed" -> {
                    badge.setBackground(AppTheme.COMPLETED_BG);
                    badge.setForeground(AppTheme.COMPLETED_FG);
                }
                default -> {
                    badge.setBackground(AppTheme.TABLE_HEADER);
                    badge.setForeground(AppTheme.TEXT_MUTED);
                }
            }
            return this;
        }
    }
}
