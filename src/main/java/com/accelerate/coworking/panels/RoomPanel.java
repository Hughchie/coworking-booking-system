package com.accelerate.coworking.panels;

import com.accelerate.coworking.MainJframe;
import com.accelerate.coworking.manager.RoomManager;
import com.accelerate.coworking.manager.RoomManager.RoomDetails;
import com.accelerate.coworking.manager.RoomManager.RoomSummary;
import com.accelerate.coworking.manager.RoomManager.UpcomingBooking;
import com.accelerate.coworking.manager.RoomManager.UpdateResult;
import com.accelerate.coworking.ui.AppTheme;
import com.accelerate.coworking.ui.SwingStyles;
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
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableRowSorter;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Database-backed Room Management panel.
 *
 * Room records and upcoming bookings are loaded from MySQL through
 * {@link RoomManager}. The approved layout, validation, number filter,
 * text-only controls, and status badges are preserved.
 */
public class RoomPanel extends JPanel {

    private static final String BOOKINGS_EMPTY_CARD = "bookings-empty";
    private static final String BOOKINGS_TABLE_CARD = "bookings-table";
    private static final String TYPE_PLACEHOLDER = "Select room type";
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    private final MainJframe mainFrame;
    private final RoomManager roomManager = new RoomManager();

    private final JLabel lblTitle = new JLabel("Room Management");
    private final JLabel lblSubtitle = new JLabel(
            "Add, update, search, and manage rooms and workspaces."
    );

    private final JTextField txtRoomID = new JTextField("Auto-generated");
    private final JTextField txtRoomName = new JTextField();
    private final JComboBox<String> cboRoomType = new JComboBox<>(new String[]{
        TYPE_PLACEHOLDER,
        "Co-Working Space",
        "Meeting Room",
        "Conference Room"
    });
    private final JTextField txtCapacity = new JTextField();
    private final JTextArea txtAmenities = new JTextArea(3, 20);

    // Booked is derived from confirmed bookings, so it is not manually chosen.
    private final JComboBox<String> cboStatus = new JComboBox<>(new String[]{
        "Available",
        "Maintenance"
    });
    private final JLabel lblFormError = new JLabel(" ");

    private final JButton btnClear = new JButton("Clear");
    private final JButton btnSave = new JButton("Save Room");
    private final JButton btnUpdate = new JButton("Update Room");
    private final JButton btnSetMaintenance = new JButton("Set Maintenance");

    private final JTextField txtSearch = new JTextField();
    private final JComboBox<String> cboTypeFilter = new JComboBox<>(new String[]{
        "All Types",
        "Co-Working Space",
        "Meeting Room",
        "Conference Room"
    });
    private final JComboBox<String> cboStatusFilter = new JComboBox<>(new String[]{
        "All Statuses",
        "Available",
        "Booked",
        "Maintenance"
    });
    private final JButton btnSearch = new JButton("Search");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JLabel lblTotal = new JLabel("Total: 0");

    private final DefaultTableModel roomTableModel = new DefaultTableModel(
            new String[]{
                "Room ID",
                "Room Name",
                "Room Type",
                "Capacity",
                "Amenities",
                "Status"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblRooms = new JTable(roomTableModel);
    private final JScrollPane scrRooms = new JScrollPane(tblRooms);
    private final TableRowSorter<DefaultTableModel> roomSorter =
            new TableRowSorter<>(roomTableModel);

    private final DefaultTableModel bookingTableModel = new DefaultTableModel(
            new String[]{
                "Booking ID",
                "Client",
                "Booking Date",
                "Start Time",
                "End Time",
                "Participants",
                "Status"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblUpcomingBookings = new JTable(bookingTableModel);
    private final JScrollPane scrUpcomingBookings =
            new JScrollPane(tblUpcomingBookings);
    private final CardLayout bookingsCardLayout = new CardLayout();
    private final JPanel pnlBookingsContent = new JPanel(bookingsCardLayout);
    private final JLabel lblBookingsTitle = new JLabel(
            "Selected Room Upcoming Bookings"
    );
    private final JLabel lblBookingsEmpty = new JLabel(
            "Select a room record to view upcoming bookings.",
            SwingConstants.CENTER
    );

    private final JLabel lblStatus = new JLabel(
            "Ready. Select a room record or enter new room information."
    );

    private int selectedModelRow = -1;
    private int selectedRoomId = -1;
    private String selectedBaseStatus = "Available";

    public RoomPanel(MainJframe mainFrame) {
        this.mainFrame = mainFrame;
        initializePanel();
        configureEvents();
        loadRoomsFromDatabase("", "All Types", "All Statuses");
        clearForm(false);
    }

    private void initializePanel() {
        setLayout(new BorderLayout(0, AppTheme.SECTION_GAP));
        setBackground(AppTheme.BACKGROUND);
        setBorder(new EmptyBorder(
                AppTheme.OUTER_MARGIN,
                AppTheme.OUTER_MARGIN,
                10,
                AppTheme.OUTER_MARGIN
        ));

        add(createPageHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);

        configureFields();
        configureButtons();
        configureRoomTable();
        configureBookingTable();
        updateControlStates();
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
        gbc.gridy = 0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        gbc.gridx = 0;
        gbc.weightx = 0.32;
        gbc.insets = new Insets(0, 0, 0, AppTheme.SECTION_GAP / 2);
        main.add(createRoomInformationCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.68;
        gbc.insets = new Insets(0, AppTheme.SECTION_GAP / 2, 0, 0);
        main.add(createRightColumn(), gbc);

        return main;
    }

    private JPanel createRoomInformationCard() {
        JPanel card = createCard("Room Information");
        card.setMinimumSize(new Dimension(285, 500));
        card.setPreferredSize(new Dimension(315, 600));

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setBackground(AppTheme.SURFACE);
        body.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));

        fields.add(createField("Room ID", txtRoomID, false));
        fields.add(Box.createVerticalStrut(5));
        fields.add(createField("Room Name *", txtRoomName, true));
        fields.add(Box.createVerticalStrut(5));
        fields.add(createComboField("Room Type *", cboRoomType));
        fields.add(Box.createVerticalStrut(5));
        fields.add(createField("Capacity *", txtCapacity, true));
        fields.add(Box.createVerticalStrut(5));
        fields.add(createAmenitiesField());
        fields.add(Box.createVerticalStrut(5));
        fields.add(createComboField("Status", cboStatus));

        JScrollPane fieldsScroll = new JScrollPane(fields);
        fieldsScroll.setBorder(null);
        fieldsScroll.setOpaque(false);
        fieldsScroll.getViewport().setOpaque(false);
        fieldsScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        fieldsScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        JPanel actions = new JPanel(new BorderLayout(0, 8));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createMatteBorder(
                1, 0, 0, 0, AppTheme.BORDER
        ));

        lblFormError.setFont(AppTheme.STATUS_FONT);
        lblFormError.setForeground(AppTheme.ERROR);
        lblFormError.setPreferredSize(new Dimension(10, 20));
        lblFormError.setBorder(new EmptyBorder(5, 0, 0, 0));

        JPanel buttonGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonGrid.setOpaque(false);
        buttonGrid.add(btnClear);
        buttonGrid.add(btnSave);
        buttonGrid.add(btnUpdate);
        buttonGrid.add(btnSetMaintenance);

        actions.add(lblFormError, BorderLayout.NORTH);
        actions.add(buttonGrid, BorderLayout.CENTER);

        body.add(fieldsScroll, BorderLayout.CENTER);
        body.add(actions, BorderLayout.SOUTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createField(
            String labelText,
            JTextField field,
            boolean editable
    ) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JLabel label = new JLabel(labelText);
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(11f));
        label.setForeground(AppTheme.TEXT_MUTED);

        field.setEditable(editable);
        SwingStyles.styleInput(field);
        if (!editable) {
            field.setBackground(AppTheme.TABLE_HEADER);
            field.setForeground(AppTheme.TEXT_MUTED);
        }

        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createComboField(
            String labelText,
            JComboBox<String> comboBox
    ) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JLabel label = new JLabel(labelText);
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(11f));
        label.setForeground(AppTheme.TEXT_MUTED);
        SwingStyles.styleInput(comboBox);

        panel.add(label, BorderLayout.NORTH);
        panel.add(comboBox, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAmenitiesField() {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.setMinimumSize(new Dimension(100, 88));
        panel.setPreferredSize(new Dimension(100, 100));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JLabel label = new JLabel("Amenities");
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(11f));
        label.setForeground(AppTheme.TEXT_MUTED);

        txtAmenities.setFont(AppTheme.BODY_FONT);
        txtAmenities.setLineWrap(true);
        txtAmenities.setWrapStyleWord(true);
        txtAmenities.setTabSize(4);
        txtAmenities.setBorder(new EmptyBorder(7, 8, 7, 8));
        txtAmenities.putClientProperty(
                "JTextArea.placeholderText",
                "Projector, Whiteboard, Video Conferencing..."
        );

        JScrollPane scroll = new JScrollPane(txtAmenities);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        panel.add(label, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRightColumn() {
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        gbc.gridy = 0;
        gbc.weighty = 0.60;
        gbc.insets = new Insets(0, 0, AppTheme.SECTION_GAP / 2, 0);
        right.add(createRoomRecordsCard(), gbc);

        gbc.gridy = 1;
        gbc.weighty = 0.40;
        gbc.insets = new Insets(AppTheme.SECTION_GAP / 2, 0, 0, 0);
        right.add(createUpcomingBookingsCard(), gbc);

        return right;
    }

    private JPanel createRoomRecordsCard() {
        JPanel card = createCardWithRightLabel("Room Records", lblTotal);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setBackground(AppTheme.SURFACE);
        body.setBorder(new EmptyBorder(10, 10, 10, 10));
        body.add(createSearchRow(), BorderLayout.NORTH);
        body.add(scrRooms, BorderLayout.CENTER);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createSearchRow() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);

        txtSearch.putClientProperty(
                "JTextField.placeholderText",
                "Search rooms..."
        );
        txtSearch.setToolTipText(
                "Search room ID, name, type, or amenities"
        );
        SwingStyles.styleInput(txtSearch);
        SwingStyles.styleInput(cboTypeFilter);
        SwingStyles.styleInput(cboStatusFilter);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 8);

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        row.add(txtSearch, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0;
        cboTypeFilter.setPreferredSize(new Dimension(135, 35));
        row.add(cboTypeFilter, gbc);

        gbc.gridx = 2;
        cboStatusFilter.setPreferredSize(new Dimension(120, 35));
        row.add(cboStatusFilter, gbc);

        gbc.gridx = 3;
        btnSearch.setPreferredSize(new Dimension(90, 35));
        row.add(btnSearch, gbc);

        gbc.gridx = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        btnRefresh.setPreferredSize(new Dimension(78, 35));
        btnRefresh.setMinimumSize(new Dimension(78, 35));
        row.add(btnRefresh, gbc);

        return row;
    }

    private JPanel createUpcomingBookingsCard() {
        JPanel card = createCard(null);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BACKGROUND);
        header.setBorder(new EmptyBorder(10, 12, 10, 12));
        lblBookingsTitle.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(12f));
        lblBookingsTitle.setForeground(AppTheme.PRIMARY_DARK);
        header.add(lblBookingsTitle, BorderLayout.WEST);

        JPanel emptyPanel = new JPanel(new GridBagLayout());
        emptyPanel.setBackground(AppTheme.BACKGROUND);
        emptyPanel.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        lblBookingsEmpty.setIcon(null);
        lblBookingsEmpty.setFont(AppTheme.BODY_FONT.deriveFont(Font.ITALIC));
        lblBookingsEmpty.setForeground(AppTheme.TEXT_MUTED);
        emptyPanel.add(lblBookingsEmpty);

        pnlBookingsContent.setOpaque(false);
        pnlBookingsContent.add(emptyPanel, BOOKINGS_EMPTY_CARD);
        pnlBookingsContent.add(scrUpcomingBookings, BOOKINGS_TABLE_CARD);
        bookingsCardLayout.show(pnlBookingsContent, BOOKINGS_EMPTY_CARD);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(AppTheme.SURFACE);
        body.setBorder(new EmptyBorder(10, 10, 10, 10));
        body.add(pnlBookingsContent, BorderLayout.CENTER);

        card.add(header, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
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

        if (title != null) {
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(AppTheme.BACKGROUND);
            header.setBorder(new EmptyBorder(10, 12, 10, 12));

            JLabel label = new JLabel(title);
            label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(12f));
            label.setForeground(AppTheme.PRIMARY_DARK);
            header.add(label, BorderLayout.WEST);
            card.add(header, BorderLayout.NORTH);
        }
        return card;
    }

    private JPanel createCardWithRightLabel(String title, JLabel rightLabel) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(AppTheme.SURFACE);
        card.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BACKGROUND);
        header.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel label = new JLabel(title);
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(12f));
        label.setForeground(AppTheme.PRIMARY_DARK);
        rightLabel.setFont(AppTheme.STATUS_FONT.deriveFont(11f));
        rightLabel.setForeground(AppTheme.TEXT_MUTED);

        header.add(label, BorderLayout.WEST);
        header.add(rightLabel, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);
        return card;
    }

    private void configureFields() {
        txtRoomID.setFocusable(false);
        txtRoomID.setHorizontalAlignment(SwingConstants.LEFT);
        txtRoomName.putClientProperty(
                "JTextField.placeholderText",
                "Enter room name"
        );
        txtCapacity.putClientProperty(
                "JTextField.placeholderText",
                "Enter maximum occupancy"
        );

        ((AbstractDocument) txtCapacity.getDocument())
                .setDocumentFilter(new DigitsOnlyFilter(4));
    }

    private void configureButtons() {
        SwingStyles.styleSecondaryButton(btnClear);
        SwingStyles.stylePrimaryButton(btnSave);
        SwingStyles.stylePrimaryButton(btnUpdate);
        SwingStyles.styleAccentButton(btnSetMaintenance);
        SwingStyles.stylePrimaryButton(btnSearch);
        SwingStyles.styleSecondaryButton(btnRefresh);

        JButton[] formButtons = {
            btnClear,
            btnSave,
            btnUpdate,
            btnSetMaintenance
        };
        for (JButton button : formButtons) {
            button.setPreferredSize(new Dimension(120, 35));
        }

        btnSearch.setPreferredSize(new Dimension(90, 35));

        // Text-only controls avoid missing glyphs from icon fonts.
        btnRefresh.setIcon(null);
        btnRefresh.setText("Refresh");
        btnRefresh.setFont(AppTheme.BUTTON_FONT);
        btnRefresh.setMargin(new Insets(5, 10, 5, 10));
        lblBookingsEmpty.setIcon(null);
        lblStatus.setIcon(null);
    }

    private void configureRoomTable() {
        SwingStyles.styleTable(tblRooms, scrRooms);
        tblRooms.setRowSorter(roomSorter);
        tblRooms.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblRooms.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        TableColumnModel columns = tblRooms.getColumnModel();
        int[] widths = {95, 115, 120, 70, 185, 90};
        for (int i = 0; i < widths.length; i++) {
            columns.getColumn(i).setPreferredWidth(widths[i]);
        }
        columns.getColumn(3).setCellRenderer(new CenterRenderer());
        columns.getColumn(5).setCellRenderer(new RoomStatusBadgeRenderer());
        scrRooms.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
    }

    private void configureBookingTable() {
        SwingStyles.styleTable(tblUpcomingBookings, scrUpcomingBookings);
        tblUpcomingBookings.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        tblUpcomingBookings.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        TableColumnModel columns = tblUpcomingBookings.getColumnModel();
        int[] widths = {115, 145, 110, 95, 95, 90, 100};
        for (int i = 0; i < widths.length; i++) {
            columns.getColumn(i).setPreferredWidth(widths[i]);
        }
        columns.getColumn(5).setCellRenderer(new CenterRenderer());
        columns.getColumn(6).setCellRenderer(new BookingStatusBadgeRenderer());
    }

    private void configureEvents() {
        DocumentListener formListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                updateControlStates();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                updateControlStates();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                updateControlStates();
            }
        };
        txtRoomName.getDocument().addDocumentListener(formListener);
        txtCapacity.getDocument().addDocumentListener(formListener);
        cboRoomType.addActionListener(event -> updateControlStates());
        cboStatus.addActionListener(event -> updateControlStates());

        DocumentListener searchListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                updateSearchButtonState();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                updateSearchButtonState();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                updateSearchButtonState();
            }
        };
        txtSearch.getDocument().addDocumentListener(searchListener);
        cboTypeFilter.addActionListener(event -> updateSearchButtonState());
        cboStatusFilter.addActionListener(event -> updateSearchButtonState());

        btnSearch.addActionListener(event -> applyFilters());
        txtSearch.addActionListener(event -> {
            if (btnSearch.isEnabled()) {
                applyFilters();
            }
        });
        btnRefresh.addActionListener(event -> refreshTableView());
        btnClear.addActionListener(event -> clearForm(true));
        btnSave.addActionListener(event -> saveRoom());
        btnUpdate.addActionListener(event -> updateRoom());
        btnSetMaintenance.addActionListener(event -> setMaintenance());

        tblRooms.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                loadSelectedRoom();
            }
        });
    }

    private boolean loadRoomsFromDatabase(
            String query,
            String type,
            String status
    ) {
        try {
            List<RoomSummary> rooms =
                    roomManager.findRooms(query, type, status);

            roomTableModel.setRowCount(0);

            for (RoomSummary room : rooms) {
                roomTableModel.addRow(new Object[]{
                    room.displayId(),
                    room.roomName(),
                    room.roomType(),
                    room.capacity(),
                    blankAsDash(room.amenities()),
                    room.effectiveStatus()
                });
            }

            updateTotalLabel();
            return true;
        } catch (SQLException ex) {
            showDatabaseError("load room records", ex);
            return false;
        }
    }

    private void applyFilters() {
        String query = txtSearch.getText().trim();
        String type = String.valueOf(cboTypeFilter.getSelectedItem());
        String status = String.valueOf(cboStatusFilter.getSelectedItem());

        clearForm(false);

        if (!loadRoomsFromDatabase(query, type, status)) {
            return;
        }

        if (roomTableModel.getRowCount() == 0) {
            SwingStyles.showStatus(lblStatus, "No matching rooms found.");
        } else {
            SwingStyles.showStatus(
                    lblStatus,
                    "Filters applied. " + roomTableModel.getRowCount()
                    + " room record(s) displayed."
            );
        }
    }

    private void refreshTableView() {
        txtSearch.setText("");
        cboTypeFilter.setSelectedItem("All Types");
        cboStatusFilter.setSelectedItem("All Statuses");
        clearForm(false);

        if (loadRoomsFromDatabase("", "All Types", "All Statuses")) {
            SwingStyles.showStatus(lblStatus, "Room records refreshed.");
        }
    }

    private void loadSelectedRoom() {
        int viewRow = tblRooms.getSelectedRow();

        if (viewRow < 0) {
            selectedModelRow = -1;
            selectedRoomId = -1;
            selectedBaseStatus = "Available";
            clearUpcomingBookings();
            updateControlStates();
            return;
        }

        selectedModelRow = tblRooms.convertRowIndexToModel(viewRow);
        selectedRoomId = parseNumericId(valueAt(selectedModelRow, 0));

        if (selectedRoomId < 0) {
            showFormErrorMessage("The selected room ID is invalid.");
            return;
        }

        try {
            RoomDetails room = roomManager.findById(selectedRoomId)
                    .orElseThrow(() -> new SQLException(
                            "The selected room record no longer exists."
                    ));

            selectedBaseStatus = room.baseStatus();

            txtRoomID.setText(room.displayId());
            txtRoomName.setText(room.roomName());
            cboRoomType.setSelectedItem(room.roomType());
            txtCapacity.setText(String.valueOf(room.capacity()));
            txtAmenities.setText(room.amenities());
            cboStatus.setSelectedItem(room.baseStatus());
            lblFormError.setText(" ");

            loadUpcomingBookings(
                    room.roomId(),
                    room.roomName()
            );

            updateControlStates();
            SwingStyles.showStatus(
                    lblStatus,
                    "Selected room: " + room.roomName()
                    + " (" + room.displayId() + ")."
            );
        } catch (SQLException ex) {
            clearForm(false);
            showDatabaseError("load the selected room", ex);
        }
    }

    private void saveRoom() {
        if (!validateForm(-1)) {
            return;
        }

        try {
            roomManager.createRoom(
                    txtRoomName.getText(),
                    String.valueOf(cboRoomType.getSelectedItem()),
                    Integer.parseInt(txtCapacity.getText().trim()),
                    txtAmenities.getText(),
                    String.valueOf(cboStatus.getSelectedItem())
            );

            txtSearch.setText("");
            cboTypeFilter.setSelectedItem("All Types");
            cboStatusFilter.setSelectedItem("All Statuses");
            clearForm(false);
            loadRoomsFromDatabase("", "All Types", "All Statuses");
            SwingStyles.showSuccess(lblStatus, "Room registered successfully.");
        } catch (SQLException ex) {
            showDatabaseError("save the room", ex);
        }
    }

    private void updateRoom() {
        if (selectedRoomId < 0 || !validateForm(selectedRoomId)) {
            return;
        }

        int roomId = selectedRoomId;

        try {
            UpdateResult result = roomManager.updateRoom(
                    roomId,
                    txtRoomName.getText(),
                    String.valueOf(cboRoomType.getSelectedItem()),
                    Integer.parseInt(txtCapacity.getText().trim()),
                    txtAmenities.getText(),
                    String.valueOf(cboStatus.getSelectedItem())
            );

            if (result == UpdateResult.MAINTENANCE_BLOCKED) {
                showFormError(
                        "Cannot set Maintenance while a confirmed booking exists.",
                        cboStatus
                );
                return;
            }

            if (result == UpdateResult.NOT_FOUND) {
                throw new SQLException(
                        "The room record was not updated because it no longer exists."
                );
            }

            loadRoomsFromDatabase(
                    txtSearch.getText().trim(),
                    String.valueOf(cboTypeFilter.getSelectedItem()),
                    String.valueOf(cboStatusFilter.getSelectedItem())
            );
            selectRoomRowById(roomId);
            SwingStyles.showSuccess(
                    lblStatus,
                    "Room information updated successfully."
            );
        } catch (SQLException ex) {
            showDatabaseError("update the room", ex);
        }
    }

    private void setMaintenance() {
        if (selectedRoomId < 0) {
            return;
        }

        String roomName = txtRoomName.getText().trim();

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Set " + roomName + " to Maintenance?",
                "Set Room Maintenance",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        int roomId = selectedRoomId;

        try {
            UpdateResult result = roomManager.setMaintenance(roomId);

            if (result == UpdateResult.MAINTENANCE_BLOCKED) {
                JOptionPane.showMessageDialog(
                        this,
                        "This room has a current or upcoming confirmed booking. "
                        + "Cancel or reassign the booking before setting the room "
                        + "to Maintenance.",
                        "Maintenance Not Allowed",
                        JOptionPane.WARNING_MESSAGE
                );
                SwingStyles.showError(
                        lblStatus,
                        "Maintenance blocked because a confirmed booking exists."
                );
                return;
            }

            if (result == UpdateResult.NOT_FOUND) {
                throw new SQLException(
                        "The room record was not updated because it no longer exists."
                );
            }

            loadRoomsFromDatabase(
                    txtSearch.getText().trim(),
                    String.valueOf(cboTypeFilter.getSelectedItem()),
                    String.valueOf(cboStatusFilter.getSelectedItem())
            );
            selectRoomRowById(roomId);
            SwingStyles.showSuccess(
                    lblStatus,
                    "Room set to Maintenance successfully."
            );
        } catch (SQLException ex) {
            showDatabaseError("set the room to Maintenance", ex);
        }
    }

    private boolean validateForm(int ignoredRoomId) {
        String roomName = txtRoomName.getText().trim();
        String roomType = String.valueOf(cboRoomType.getSelectedItem());
        String capacityText = txtCapacity.getText().trim();

        if (roomName.isBlank()) {
            showFormError("Room name is required.", txtRoomName);
            return false;
        }

        if (TYPE_PLACEHOLDER.equals(roomType)) {
            showFormError("Select a room type.", cboRoomType);
            return false;
        }

        if (capacityText.isBlank()) {
            showFormError("Capacity is required.", txtCapacity);
            return false;
        }

        int capacity;

        try {
            capacity = Integer.parseInt(capacityText);
        } catch (NumberFormatException exception) {
            showFormError("Capacity must be a whole number.", txtCapacity);
            return false;
        }

        if (capacity < 1 || capacity > 9999) {
            showFormError(
                    "Capacity must be between 1 and 9999.",
                    txtCapacity
            );
            return false;
        }

        try {
            if (roomManager.roomNameExists(roomName, ignoredRoomId)) {
                showFormError(
                        "A room with this name already exists.",
                        txtRoomName
                );
                return false;
            }
        } catch (SQLException ex) {
            showDatabaseError("validate the room information", ex);
            return false;
        }

        lblFormError.setText(" ");
        return true;
    }

    private void showFormError(String message, JComponent component) {
        lblFormError.setText(message);
        lblFormError.setForeground(AppTheme.ERROR);
        component.requestFocusInWindow();
    }

    private void showFormErrorMessage(String message) {
        lblFormError.setText(message);
        lblFormError.setForeground(AppTheme.ERROR);
    }

    private void clearForm(boolean showMessage) {
        selectedModelRow = -1;
        selectedRoomId = -1;
        selectedBaseStatus = "Available";
        tblRooms.clearSelection();
        txtRoomID.setText("Auto-generated");
        txtRoomName.setText("");
        cboRoomType.setSelectedItem(TYPE_PLACEHOLDER);
        txtCapacity.setText("");
        txtAmenities.setText("");
        cboStatus.setSelectedItem("Available");
        lblFormError.setText(" ");
        clearUpcomingBookings();
        updateControlStates();

        if (showMessage) {
            SwingStyles.showStatus(
                    lblStatus,
                    "Ready. Enter new room information."
            );
        }
    }

    private void clearUpcomingBookings() {
        bookingTableModel.setRowCount(0);
        lblBookingsTitle.setText("Selected Room Upcoming Bookings");
        lblBookingsEmpty.setText(
                "Select a room record to view upcoming bookings."
        );
        bookingsCardLayout.show(pnlBookingsContent, BOOKINGS_EMPTY_CARD);
    }

    private void loadUpcomingBookings(int roomId, String roomName) {
        bookingTableModel.setRowCount(0);
        lblBookingsTitle.setText(
                "Selected Room Upcoming Bookings - " + roomName
        );

        try {
            List<UpcomingBooking> bookings =
                    roomManager.findUpcomingBookings(roomId);

            if (bookings.isEmpty()) {
                lblBookingsEmpty.setText(
                        "No upcoming bookings found for this room."
                );
                bookingsCardLayout.show(
                        pnlBookingsContent,
                        BOOKINGS_EMPTY_CARD
                );
                return;
            }

            for (UpcomingBooking booking : bookings) {
                bookingTableModel.addRow(new Object[]{
                    booking.displayId(),
                    booking.clientName(),
                    DATE_FORMAT.format(booking.bookingDate()),
                    TIME_FORMAT.format(booking.startTime()),
                    TIME_FORMAT.format(booking.endTime()),
                    booking.participants(),
                    booking.status()
                });
            }

            bookingsCardLayout.show(
                    pnlBookingsContent,
                    BOOKINGS_TABLE_CARD
            );
        } catch (SQLException ex) {
            lblBookingsEmpty.setText(
                    "Unable to load upcoming bookings."
            );
            bookingsCardLayout.show(
                    pnlBookingsContent,
                    BOOKINGS_EMPTY_CARD
            );
            showDatabaseError("load upcoming bookings", ex);
        }
    }

    private void updateControlStates() {
        boolean requiredComplete =
                !txtRoomName.getText().trim().isBlank()
                && cboRoomType.getSelectedIndex() > 0
                && isPositiveCapacity(txtCapacity.getText());

        boolean hasSelection =
                selectedModelRow >= 0 && selectedRoomId >= 0;

        boolean isMaintenance = hasSelection
                && "Maintenance".equalsIgnoreCase(selectedBaseStatus);

        btnSave.setEnabled(!hasSelection && requiredComplete);
        btnUpdate.setEnabled(hasSelection && requiredComplete);
        btnSetMaintenance.setEnabled(hasSelection && !isMaintenance);
        updateSearchButtonState();
    }

    private void updateSearchButtonState() {
        boolean hasQuery = !txtSearch.getText().trim().isBlank();
        boolean hasTypeFilter = !"All Types".equals(
                String.valueOf(cboTypeFilter.getSelectedItem())
        );
        boolean hasStatusFilter = !"All Statuses".equals(
                String.valueOf(cboStatusFilter.getSelectedItem())
        );
        btnSearch.setEnabled(hasQuery || hasTypeFilter || hasStatusFilter);
    }

    private void updateTotalLabel() {
        lblTotal.setText("Total: " + roomTableModel.getRowCount());
    }

    private void selectRoomRowById(int roomId) {
        for (int modelRow = 0;
                modelRow < roomTableModel.getRowCount();
                modelRow++) {

            if (parseNumericId(valueAt(modelRow, 0)) == roomId) {
                int viewRow = tblRooms.convertRowIndexToView(modelRow);

                if (viewRow >= 0) {
                    tblRooms.setRowSelectionInterval(viewRow, viewRow);
                    tblRooms.scrollRectToVisible(
                            tblRooms.getCellRect(viewRow, 0, true)
                    );
                }
                return;
            }
        }
    }

    private int parseNumericId(String displayId) {
        if (displayId == null || displayId.isBlank()) {
            return -1;
        }

        int separator = displayId.lastIndexOf('-');

        if (separator < 0 || separator == displayId.length() - 1) {
            return -1;
        }

        try {
            return Integer.parseInt(displayId.substring(separator + 1));
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private void showDatabaseError(
            String action,
            SQLException exception
    ) {
        String message = exception.getMessage();

        if (message == null || message.isBlank()) {
            message = exception.getClass().getSimpleName();
        }

        SwingStyles.showError(
                lblStatus,
                "Unable to " + action + "."
        );

        JOptionPane.showMessageDialog(
                this,
                "Unable to " + action + ".\n\n" + message,
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private boolean isPositiveCapacity(String value) {
        try {
            return Integer.parseInt(value.trim()) > 0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private String valueAt(int row, int column) {
        Object value = roomTableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private String blankAsDash(String text) {
        String value = text == null ? "" : text.trim();
        return value.isBlank() ? "-" : value;
    }

    private String dashAsBlank(String text) {
        return "-".equals(text) ? "" : text;
    }

    /**
     * Called by MainJframe whenever this CardLayout screen becomes visible.
     * Reloads room data from MySQL using the current search and filter values.
     */
    public void refreshData() {
        clearForm(false);
        loadRoomsFromDatabase(
                txtSearch.getText().trim(),
                String.valueOf(cboTypeFilter.getSelectedItem()),
                String.valueOf(cboStatusFilter.getSelectedItem())
        );
        updateControlStates();
    }

    private static final class DigitsOnlyFilter extends DocumentFilter {

        private final int maxLength;

        private DigitsOnlyFilter(int maxLength) {
            this.maxLength = maxLength;
        }

        @Override
        public void insertString(
                FilterBypass fb,
                int offset,
                String text,
                AttributeSet attributes
        ) throws BadLocationException {
            replace(fb, offset, 0, text, attributes);
        }

        @Override
        public void replace(
                FilterBypass fb,
                int offset,
                int length,
                String text,
                AttributeSet attributes
        ) throws BadLocationException {
            if (text == null) {
                return;
            }

            String current = fb.getDocument().getText(
                    0,
                    fb.getDocument().getLength()
            );
            String candidate = current.substring(0, offset)
                    + text
                    + current.substring(offset + length);

            if (candidate.matches("[0-9]*")
                    && candidate.length() <= maxLength) {
                fb.replace(offset, length, text, attributes);
            }
        }
    }

    private static final class CenterRenderer
            extends DefaultTableCellRenderer {

        private CenterRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }
    }

    private static final class RoomStatusBadgeRenderer
            extends JPanel implements TableCellRenderer {

        private final JLabel badge = new JLabel("", SwingConstants.CENTER);

        private RoomStatusBadgeRenderer() {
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
                case "Available" -> {
                    badge.setBackground(AppTheme.CONFIRMED_BG);
                    badge.setForeground(AppTheme.PRIMARY);
                }
                case "Booked" -> {
                    badge.setBackground(AppTheme.PENDING_BG);
                    badge.setForeground(AppTheme.PENDING_FG);
                }
                case "Maintenance" -> {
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

    private static final class BookingStatusBadgeRenderer
            extends JPanel implements TableCellRenderer {

        private final JLabel badge = new JLabel("", SwingConstants.CENTER);

        private BookingStatusBadgeRenderer() {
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
                case "Confirmed" -> {
                    badge.setBackground(AppTheme.CONFIRMED_BG);
                    badge.setForeground(AppTheme.CONFIRMED_FG);
                }
                case "Pending" -> {
                    badge.setBackground(AppTheme.PENDING_BG);
                    badge.setForeground(AppTheme.PENDING_FG);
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
