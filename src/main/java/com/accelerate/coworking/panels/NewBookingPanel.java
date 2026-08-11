package com.accelerate.coworking.panels;

import com.accelerate.coworking.MainJframe;
import com.accelerate.coworking.manager.BookingManager;
import com.accelerate.coworking.manager.BookingManager.AvailabilityResult;
import com.accelerate.coworking.manager.BookingManager.ClientOption;
import com.accelerate.coworking.manager.BookingManager.CreateResult;
import com.accelerate.coworking.manager.BookingManager.CreateStatus;
import com.accelerate.coworking.manager.BookingManager.RoomOption;
import com.accelerate.coworking.manager.BookingManager.ScheduleEntry;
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
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Creates Pending room bookings using real client, room, and booking records.
 */
public class NewBookingPanel extends JPanel {

    private static final String DETAILS_EMPTY_CARD = "details-empty";
    private static final String DETAILS_VALUE_CARD = "details-values";
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a");

    private final MainJframe mainFrame;
    private final BookingManager bookingManager = new BookingManager();

    private final JLabel lblTitle = new JLabel("New Booking");
    private final JLabel lblSubtitle = new JLabel(
            "Create and validate room reservations for registered clients."
    );

    private final JTextField txtBookingID =
            new JTextField("Auto-generated");
    private final JComboBox<ClientOption> cboClient = new JComboBox<>();
    private final JComboBox<RoomOption> cboRoom = new JComboBox<>();
    private final DatePicker dateBooking = new DatePicker();
    private final TimePicker timeStart = new TimePicker();
    private final TimePicker timeEnd = new TimePicker();
    private final JTextField txtParticipants = new JTextField();
    private final JLabel lblFormMessage = new JLabel(" ");

    private final JButton btnClear = new JButton("Clear");
    private final JButton btnCheckAvailability =
            new JButton("Check Availability");
    private final JButton btnCreateBooking = new JButton("Create Booking");

    private final CardLayout detailsCardLayout = new CardLayout();
    private final JPanel pnlDetailsContent = new JPanel(detailsCardLayout);
    private final JLabel lblDetailsEmpty = new JLabel(
            "Select a client and room to view booking details.",
            SwingConstants.CENTER
    );

    private final JLabel lblClientNameValue = new JLabel("-");
    private final JLabel lblClientContactValue = new JLabel("-");
    private final JLabel lblClientCompanyValue = new JLabel("-");
    private final JLabel lblRoomNameValue = new JLabel("-");
    private final JLabel lblRoomTypeValue = new JLabel("-");
    private final JLabel lblRoomCapacityValue = new JLabel("-");
    private final JLabel lblRoomAmenitiesValue = new JLabel("-");
    private final JLabel lblRoomStatusValue = new JLabel("-");

    private final DefaultTableModel scheduleTableModel =
            new DefaultTableModel(
                    new String[]{
                        "Booking ID",
                        "Client",
                        "Date",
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

    private final JTable tblSchedule = new JTable(scheduleTableModel);
    private final JScrollPane scrSchedule = new JScrollPane(tblSchedule);
    private final JPanel pnlScheduleEmpty = new JPanel(new GridBagLayout());
    private final JLabel lblScheduleEmpty = new JLabel(
            "Select a room to view its booking schedule.",
            SwingConstants.CENTER
    );

    private final JLabel lblStatus =
            new JLabel("Ready. Enter booking information.");

    private boolean updatingControls;
    private boolean availabilityVerified;

    public NewBookingPanel(MainJframe mainFrame) {
        this.mainFrame = mainFrame;
        initializePanel();
        configureEvents();
        loadReferenceData(false);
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
        configureScheduleTable();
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
        gbc.weightx = 0.35;
        gbc.insets = new Insets(0, 0, 0, AppTheme.SECTION_GAP / 2);
        main.add(createBookingInformationCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        gbc.insets = new Insets(0, AppTheme.SECTION_GAP / 2, 0, 0);
        main.add(createRightColumn(), gbc);

        return main;
    }

    private JPanel createBookingInformationCard() {
        JPanel card = createCard("Booking Information");
        card.setMinimumSize(new Dimension(300, 520));
        card.setPreferredSize(new Dimension(335, 620));

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setBackground(AppTheme.SURFACE);
        body.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));

        fields.add(createField("Booking ID", txtBookingID));
        fields.add(Box.createVerticalStrut(6));
        fields.add(createField("Client *", cboClient));
        fields.add(Box.createVerticalStrut(6));
        fields.add(createField("Room *", cboRoom));
        fields.add(Box.createVerticalStrut(6));
        fields.add(createField("Booking Date *", dateBooking));
        fields.add(Box.createVerticalStrut(6));
        fields.add(createTimeRow());
        fields.add(Box.createVerticalStrut(6));
        fields.add(createField(
                "Number of Participants *",
                txtParticipants
        ));
        fields.add(Box.createVerticalGlue());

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
        fieldsScroll.getVerticalScrollBar().setUnitIncrement(12);

        JPanel actions = new JPanel(new BorderLayout(0, 8));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createMatteBorder(
                1,
                0,
                0,
                0,
                AppTheme.BORDER
        ));

        lblFormMessage.setFont(
                AppTheme.STATUS_FONT.deriveFont(Font.ITALIC, 11f)
        );
        lblFormMessage.setForeground(AppTheme.TEXT_MUTED);
        lblFormMessage.setPreferredSize(new Dimension(10, 38));
        lblFormMessage.setBorder(new EmptyBorder(5, 0, 0, 0));
        lblFormMessage.setVerticalAlignment(SwingConstants.CENTER);

        JPanel buttons = new JPanel(new GridBagLayout());
        buttons.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridy = 0;

        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 8, 4);
        buttons.add(btnClear, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 4, 8, 0);
        buttons.add(btnCheckAvailability, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        buttons.add(btnCreateBooking, gbc);

        actions.add(lblFormMessage, BorderLayout.NORTH);
        actions.add(buttons, BorderLayout.CENTER);

        body.add(fieldsScroll, BorderLayout.CENTER);
        body.add(actions, BorderLayout.SOUTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createTimeRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        row.add(createField("Start Time *", timeStart));
        row.add(createField("End Time *", timeEnd));
        return row;
    }

    private JPanel createField(String labelText, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        JLabel label = new JLabel(labelText);
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(11f));
        label.setForeground(AppTheme.TEXT_MUTED);

        panel.add(label, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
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
        gbc.weighty = 0.28;
        gbc.insets = new Insets(0, 0, AppTheme.SECTION_GAP / 2, 0);
        right.add(createDetailsCard(), gbc);

        gbc.gridy = 1;
        gbc.weighty = 0.72;
        gbc.insets = new Insets(AppTheme.SECTION_GAP / 2, 0, 0, 0);
        right.add(createScheduleCard(), gbc);

        return right;
    }

    private JPanel createDetailsCard() {
        JPanel card = createCard("Selected Client and Room Details");
        card.setMinimumSize(new Dimension(400, 170));
        card.setPreferredSize(new Dimension(650, 200));

        JPanel emptyPanel = new JPanel(new GridBagLayout());
        emptyPanel.setBackground(AppTheme.SURFACE);
        lblDetailsEmpty.setFont(AppTheme.BODY_FONT);
        lblDetailsEmpty.setForeground(AppTheme.TEXT_MUTED);
        lblDetailsEmpty.setIcon(null);
        emptyPanel.add(lblDetailsEmpty);

        JPanel values = new JPanel(new GridLayout(1, 2, 20, 0));
        values.setBackground(AppTheme.SURFACE);
        values.setBorder(new EmptyBorder(12, 12, 12, 12));
        values.add(createDetailsSection(
                "Client",
                new String[]{"Name", "Contact", "Company"},
                new JLabel[]{
                    lblClientNameValue,
                    lblClientContactValue,
                    lblClientCompanyValue
                }
        ));
        values.add(createDetailsSection(
                "Room",
                new String[]{
                    "Name",
                    "Type",
                    "Capacity",
                    "Amenities",
                    "Status"
                },
                new JLabel[]{
                    lblRoomNameValue,
                    lblRoomTypeValue,
                    lblRoomCapacityValue,
                    lblRoomAmenitiesValue,
                    lblRoomStatusValue
                }
        ));

        pnlDetailsContent.setOpaque(false);
        pnlDetailsContent.add(emptyPanel, DETAILS_EMPTY_CARD);
        pnlDetailsContent.add(values, DETAILS_VALUE_CARD);
        detailsCardLayout.show(pnlDetailsContent, DETAILS_EMPTY_CARD);

        card.add(pnlDetailsContent, BorderLayout.CENTER);
        return card;
    }

    private JPanel createDetailsSection(
            String heading,
            String[] labels,
            JLabel[] values
    ) {
        JPanel section = new JPanel(new GridBagLayout());
        section.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 6, 0);

        JLabel headingLabel = new JLabel(heading);
        headingLabel.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(11f));
        headingLabel.setForeground(AppTheme.PRIMARY_DARK);
        section.add(headingLabel, gbc);

        for (int index = 0; index < labels.length; index++) {
            gbc.gridy++;
            gbc.gridwidth = 1;
            gbc.gridx = 0;
            gbc.weightx = 0;
            gbc.fill = GridBagConstraints.NONE;
            gbc.insets = new Insets(1, 0, 1, 8);

            JLabel key = new JLabel(labels[index] + ":");
            key.setFont(AppTheme.BODY_FONT.deriveFont(Font.BOLD, 11f));
            key.setForeground(AppTheme.TEXT_MUTED);
            section.add(key, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(1, 0, 1, 0);

            values[index].setFont(AppTheme.BODY_FONT.deriveFont(11f));
            values[index].setForeground(AppTheme.TEXT);
            section.add(values[index], gbc);
        }

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.VERTICAL;
        section.add(Box.createVerticalGlue(), gbc);

        return section;
    }

    private JPanel createScheduleCard() {
        JPanel card = createCard("Selected Room Schedule");

        pnlScheduleEmpty.setBackground(AppTheme.SURFACE);
        lblScheduleEmpty.setFont(
                AppTheme.BODY_FONT.deriveFont(Font.ITALIC)
        );
        lblScheduleEmpty.setForeground(AppTheme.TEXT_MUTED);
        lblScheduleEmpty.setIcon(null);
        pnlScheduleEmpty.add(lblScheduleEmpty);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(AppTheme.SURFACE);
        body.setBorder(new EmptyBorder(10, 10, 10, 10));
        body.add(scrSchedule, BorderLayout.CENTER);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createStatusBar() {
        JPanel statusPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 4, 0)
        );
        statusPanel.setOpaque(false);
        statusPanel.setBorder(BorderFactory.createMatteBorder(
                1,
                0,
                0,
                0,
                AppTheme.BORDER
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

    private void configureFields() {
        txtBookingID.setEditable(false);
        txtBookingID.setFocusable(false);
        txtBookingID.setBackground(AppTheme.TABLE_HEADER);
        txtBookingID.setForeground(AppTheme.TEXT_MUTED);

        SwingStyles.styleInput(txtBookingID);
        SwingStyles.styleInput(cboClient);
        SwingStyles.styleInput(cboRoom);
        SwingStyles.styleInput(txtParticipants);

        txtParticipants.putClientProperty(
                "JTextField.placeholderText",
                "Enter participant count"
        );
        ((AbstractDocument) txtParticipants.getDocument())
                .setDocumentFilter(new DigitsOnlyFilter(4));

        dateBooking.getSettings().setFormatForDatesCommonEra("dd/MM/uuuu");
        styleDatePicker(dateBooking);
        styleTimePicker(timeStart);
        styleTimePicker(timeEnd);

        showEmptySchedule(
                "Select a room to view its booking schedule."
        );
    }

    private void styleDatePicker(DatePicker picker) {
        picker.setOpaque(false);
        picker.setPreferredSize(new Dimension(100, AppTheme.CONTROL_HEIGHT));
        picker.setMinimumSize(new Dimension(80, AppTheme.CONTROL_HEIGHT));
        picker.getComponentDateTextField().setFont(AppTheme.BODY_FONT);
        picker.getComponentToggleCalendarButton().setFocusable(false);
        picker.getComponentToggleCalendarButton().setToolTipText(
                "Choose booking date"
        );
    }

    private void styleTimePicker(TimePicker picker) {
        picker.setOpaque(false);
        picker.setPreferredSize(new Dimension(100, AppTheme.CONTROL_HEIGHT));
        picker.setMinimumSize(new Dimension(80, AppTheme.CONTROL_HEIGHT));
        picker.getComponentTimeTextField().setFont(AppTheme.BODY_FONT);
        picker.getComponentToggleTimeMenuButton().setFocusable(false);
        picker.getComponentToggleTimeMenuButton().setToolTipText(
                "Choose time"
        );
    }

    private void configureButtons() {
        SwingStyles.styleSecondaryButton(btnClear);
        SwingStyles.stylePrimaryButton(btnCheckAvailability);
        SwingStyles.stylePrimaryButton(btnCreateBooking);

        btnClear.setPreferredSize(new Dimension(120, 35));
        btnCheckAvailability.setPreferredSize(new Dimension(145, 35));
        btnCreateBooking.setPreferredSize(new Dimension(120, 35));

        btnClear.setIcon(null);
        btnCheckAvailability.setIcon(null);
        btnCreateBooking.setIcon(null);
    }

    private void configureScheduleTable() {
        SwingStyles.styleTable(tblSchedule, scrSchedule);
        tblSchedule.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblSchedule.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        TableColumnModel columns = tblSchedule.getColumnModel();
        int[] widths = {115, 145, 105, 95, 95, 90, 100};
        for (int index = 0; index < widths.length; index++) {
            columns.getColumn(index).setPreferredWidth(widths[index]);
        }

        columns.getColumn(5).setCellRenderer(new CenterRenderer());
        columns.getColumn(6).setCellRenderer(
                new BookingStatusBadgeRenderer()
        );
        scrSchedule.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
    }

    private void configureEvents() {
        cboClient.addActionListener(event -> {
            if (!updatingControls) {
                invalidateAvailability();
                updateDetailsCard();
                updateControlStates();
            }
        });

        cboRoom.addActionListener(event -> {
            if (!updatingControls) {
                invalidateAvailability();
                updateDetailsCard();
                loadSelectedRoomSchedule();
                updateControlStates();
            }
        });

        dateBooking.addDateChangeListener(event -> {
            if (!updatingControls) {
                invalidateAvailability();
                updateControlStates();
            }
        });

        timeStart.addTimeChangeListener(event -> {
            if (!updatingControls) {
                invalidateAvailability();
                updateControlStates();
            }
        });

        timeEnd.addTimeChangeListener(event -> {
            if (!updatingControls) {
                invalidateAvailability();
                updateControlStates();
            }
        });

        txtParticipants.getDocument().addDocumentListener(
                new DocumentListener() {
                    @Override
                    public void insertUpdate(DocumentEvent event) {
                        formValueChanged();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent event) {
                        formValueChanged();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent event) {
                        formValueChanged();
                    }
                }
        );

        btnClear.addActionListener(event -> clearForm(true));
        btnCheckAvailability.addActionListener(
                event -> checkAvailability()
        );
        btnCreateBooking.addActionListener(event -> createBooking());
    }

    private void formValueChanged() {
        if (!updatingControls) {
            invalidateAvailability();
            updateControlStates();
        }
    }

    private void loadReferenceData(boolean preserveSelection) {
        int previousClientId = preserveSelection && selectedClient() != null
                ? selectedClient().clientId()
                : 0;
        int previousRoomId = preserveSelection && selectedRoom() != null
                ? selectedRoom().roomId()
                : 0;

        updatingControls = true;

        try {
            List<ClientOption> clients = bookingManager.findActiveClients();
            List<RoomOption> rooms = bookingManager.findRooms();

            cboClient.removeAllItems();
            cboClient.addItem(ClientOption.placeholder());
            for (ClientOption client : clients) {
                cboClient.addItem(client);
            }

            cboRoom.removeAllItems();
            cboRoom.addItem(RoomOption.placeholder());
            for (RoomOption room : rooms) {
                cboRoom.addItem(room);
            }

            selectClientById(previousClientId);
            selectRoomById(previousRoomId);
        } catch (SQLException exception) {
            showDatabaseError(
                    "Unable to load active clients and rooms.",
                    exception
            );
        } finally {
            updatingControls = false;
        }

        updateDetailsCard();
        loadSelectedRoomSchedule();
        invalidateAvailability();
        updateControlStates();
    }

    private void selectClientById(int clientId) {
        cboClient.setSelectedIndex(0);
        if (clientId <= 0) {
            return;
        }

        for (int index = 1; index < cboClient.getItemCount(); index++) {
            if (cboClient.getItemAt(index).clientId() == clientId) {
                cboClient.setSelectedIndex(index);
                return;
            }
        }
    }

    private void selectRoomById(int roomId) {
        cboRoom.setSelectedIndex(0);
        if (roomId <= 0) {
            return;
        }

        for (int index = 1; index < cboRoom.getItemCount(); index++) {
            if (cboRoom.getItemAt(index).roomId() == roomId) {
                cboRoom.setSelectedIndex(index);
                return;
            }
        }
    }

    private void updateDetailsCard() {
        ClientOption client = selectedClient();
        RoomOption room = selectedRoom();

        if (client == null || room == null) {
            detailsCardLayout.show(
                    pnlDetailsContent,
                    DETAILS_EMPTY_CARD
            );
            return;
        }

        lblClientNameValue.setText(client.fullName());
        lblClientContactValue.setText(blankAsDash(client.contactNumber()));
        lblClientCompanyValue.setText(blankAsDash(client.company()));

        lblRoomNameValue.setText(room.roomName());
        lblRoomTypeValue.setText(room.roomType());
        lblRoomCapacityValue.setText(
                room.capacity() + " participant(s)"
        );
        lblRoomAmenitiesValue.setText(
                htmlValue(blankAsDash(room.amenities()))
        );
        lblRoomStatusValue.setText(room.effectiveStatus());
        styleRoomStatusValue(room.effectiveStatus());

        detailsCardLayout.show(
                pnlDetailsContent,
                DETAILS_VALUE_CARD
        );
    }

    private void styleRoomStatusValue(String status) {
        lblRoomStatusValue.setOpaque(true);
        lblRoomStatusValue.setHorizontalAlignment(SwingConstants.CENTER);
        lblRoomStatusValue.setBorder(new EmptyBorder(2, 6, 2, 6));

        switch (status) {
            case "Available" -> {
                lblRoomStatusValue.setBackground(AppTheme.CONFIRMED_BG);
                lblRoomStatusValue.setForeground(AppTheme.PRIMARY);
            }
            case "Booked" -> {
                lblRoomStatusValue.setBackground(AppTheme.PENDING_BG);
                lblRoomStatusValue.setForeground(AppTheme.PENDING_FG);
            }
            case "Maintenance" -> {
                lblRoomStatusValue.setBackground(AppTheme.COMPLETED_BG);
                lblRoomStatusValue.setForeground(AppTheme.COMPLETED_FG);
            }
            default -> {
                lblRoomStatusValue.setBackground(AppTheme.TABLE_HEADER);
                lblRoomStatusValue.setForeground(AppTheme.TEXT_MUTED);
            }
        }
    }

    private void loadSelectedRoomSchedule() {
        RoomOption room = selectedRoom();
        scheduleTableModel.setRowCount(0);

        if (room == null) {
            showEmptySchedule(
                    "Select a room to view its booking schedule."
            );
            return;
        }

        try {
            List<ScheduleEntry> schedule =
                    bookingManager.findUpcomingSchedule(room.roomId());

            for (ScheduleEntry entry : schedule) {
                scheduleTableModel.addRow(new Object[]{
                    entry.displayId(),
                    entry.clientName(),
                    DATE_FORMAT.format(entry.bookingDate()),
                    TIME_FORMAT.format(entry.startTime()),
                    TIME_FORMAT.format(entry.endTime()),
                    entry.participants(),
                    entry.status()
                });
            }

            if (schedule.isEmpty()) {
                showEmptySchedule(
                        "No upcoming bookings found for this room."
                );
            } else {
                showScheduleTable();
            }
        } catch (SQLException exception) {
            showEmptySchedule("Unable to load this room's schedule.");
            showDatabaseError(
                    "Unable to load the selected room schedule.",
                    exception
            );
        }
    }

    private void showEmptySchedule(String message) {
        lblScheduleEmpty.setText(message);
        scrSchedule.setViewportView(pnlScheduleEmpty);
        scrSchedule.setColumnHeaderView(tblSchedule.getTableHeader());
    }

    private void showScheduleTable() {
        scrSchedule.setViewportView(tblSchedule);
        scrSchedule.setColumnHeaderView(tblSchedule.getTableHeader());
    }

    private void checkAvailability() {
        BookingInput input = validateAndGetInput();
        if (input == null) {
            return;
        }

        try {
            AvailabilityResult result = bookingManager.checkAvailability(
                    input.client().clientId(),
                    input.room().roomId(),
                    input.bookingDate(),
                    input.startTime(),
                    input.endTime(),
                    input.participants()
            );

            if (!result.available()) {
                availabilityVerified = false;
                showFormError(result.message(), null);
                updateControlStates();
                return;
            }

            availabilityVerified = true;
            showFormSuccess(result.message());
            SwingStyles.showSuccess(lblStatus, result.message());
            updateControlStates();
        } catch (SQLException exception) {
            availabilityVerified = false;
            updateControlStates();
            showDatabaseError(
                    "Unable to check room availability.",
                    exception
            );
        }
    }

    private void createBooking() {
        if (!availabilityVerified) {
            showFormError(
                    "Check availability before creating the booking.",
                    btnCheckAvailability
            );
            return;
        }

        BookingInput input = validateAndGetInput();
        if (input == null) {
            return;
        }

        int currentStaffId = mainFrame == null
                ? -1
                : mainFrame.getCurrentUserId();
        if (currentStaffId <= 0) {
            showFormError(
                    "Your session is invalid. Please log in again.",
                    null
            );
            SwingStyles.showError(
                    lblStatus,
                    "Your session is invalid. Please log in again."
            );
            return;
        }

        btnCreateBooking.setEnabled(false);
        btnCheckAvailability.setEnabled(false);

        try {
            CreateResult result = bookingManager.createPendingBooking(
                    input.client().clientId(),
                    input.room().roomId(),
                    currentStaffId,
                    input.bookingDate(),
                    input.startTime(),
                    input.endTime(),
                    input.participants()
            );

            if (result.status() != CreateStatus.CREATED) {
                availabilityVerified = false;
                showCreateFailure(result.status());
                updateControlStates();
                return;
            }

            String displayId = result.displayId();
            clearForm(false);
            SwingStyles.showSuccess(
                    lblStatus,
                    "Booking " + displayId
                    + " created successfully with Pending status."
            );
            showFormSuccess("Booking saved successfully.");
        } catch (SQLException exception) {
            availabilityVerified = false;
            showDatabaseError(
                    "Unable to save the booking.",
                    exception
            );
        } finally {
            updateControlStates();
        }
    }

    private void showCreateFailure(CreateStatus status) {
        String message = switch (status) {
            case CLIENT_NOT_ACTIVE ->
                "The selected client is no longer active.";
            case ROOM_NOT_FOUND ->
                "The selected room no longer exists.";
            case ROOM_MAINTENANCE ->
                "The selected room is currently under maintenance.";
            case CAPACITY_EXCEEDED ->
                "The selected room cannot accommodate the expected "
                + "number of participants.";
            case CONFLICT ->
                "This room is already booked for the selected time. "
                + "Please choose a different time or room.";
            case STAFF_NOT_ACTIVE ->
                "Your staff session is no longer active. Please log in again.";
            case CREATED -> "Booking saved successfully.";
        };

        showFormError(message, null);
        SwingStyles.showError(lblStatus, message);
        loadReferenceData(true);
    }

    private BookingInput validateAndGetInput() {
        ClientOption client = selectedClient();
        RoomOption room = selectedRoom();
        LocalDate bookingDate = dateBooking.getDate();
        LocalTime startTime = timeStart.getTime();
        LocalTime endTime = timeEnd.getTime();
        String participantsText = txtParticipants.getText().trim();

        if (client == null) {
            showFormError("Select an active client.", cboClient);
            return null;
        }
        if (room == null) {
            showFormError("Select a room.", cboRoom);
            return null;
        }
        if ("Maintenance".equalsIgnoreCase(room.baseStatus())) {
            showFormError(
                    "The selected room is currently under maintenance.",
                    cboRoom
            );
            return null;
        }
        if (bookingDate == null) {
            showFormError("Select a booking date.", dateBooking);
            return null;
        }
        if (bookingDate.isBefore(LocalDate.now())) {
            showFormError(
                    "Booking date cannot be in the past.",
                    dateBooking
            );
            return null;
        }
        if (startTime == null) {
            showFormError("Select a start time.", timeStart);
            return null;
        }
        if (endTime == null) {
            showFormError("Select an end time.", timeEnd);
            return null;
        }
        if (!endTime.isAfter(startTime)) {
            showFormError(
                    "End time must be later than start time.",
                    timeEnd
            );
            return null;
        }
        if (bookingDate.equals(LocalDate.now())
                && !startTime.isAfter(LocalTime.now())) {
            showFormError(
                    "Start time must be later than the current time.",
                    timeStart
            );
            return null;
        }
        if (participantsText.isBlank()) {
            showFormError(
                    "Enter the number of participants.",
                    txtParticipants
            );
            return null;
        }

        int participants;
        try {
            participants = Integer.parseInt(participantsText);
        } catch (NumberFormatException exception) {
            showFormError(
                    "Participant count must be a whole number.",
                    txtParticipants
            );
            return null;
        }

        if (participants < 1) {
            showFormError(
                    "Participant count must be greater than zero.",
                    txtParticipants
            );
            return null;
        }
        if (participants > room.capacity()) {
            showFormError(
                    "The selected room cannot accommodate the expected "
                    + "number of participants.",
                    txtParticipants
            );
            return null;
        }

        clearFormMessage();
        return new BookingInput(
                client,
                room,
                bookingDate,
                startTime,
                endTime,
                participants
        );
    }

    private void clearForm(boolean showMessage) {
        updatingControls = true;
        availabilityVerified = false;

        try {
            txtBookingID.setText("Auto-generated");
            if (cboClient.getItemCount() > 0) {
                cboClient.setSelectedIndex(0);
            }
            if (cboRoom.getItemCount() > 0) {
                cboRoom.setSelectedIndex(0);
            }
            dateBooking.clear();
            timeStart.clear();
            timeEnd.clear();
            txtParticipants.setText("");
            clearFormMessage();
            clearDetails();
            scheduleTableModel.setRowCount(0);
            showEmptySchedule(
                    "Select a room to view its booking schedule."
            );
        } finally {
            updatingControls = false;
        }

        updateControlStates();

        if (showMessage) {
            SwingStyles.showStatus(
                    lblStatus,
                    "Ready. Enter booking information."
            );
        }
    }

    private void clearDetails() {
        lblClientNameValue.setText("-");
        lblClientContactValue.setText("-");
        lblClientCompanyValue.setText("-");
        lblRoomNameValue.setText("-");
        lblRoomTypeValue.setText("-");
        lblRoomCapacityValue.setText("-");
        lblRoomAmenitiesValue.setText("-");
        lblRoomStatusValue.setText("-");
        detailsCardLayout.show(
                pnlDetailsContent,
                DETAILS_EMPTY_CARD
        );
    }

    private void invalidateAvailability() {
        if (availabilityVerified) {
            availabilityVerified = false;
            clearFormMessage();
            SwingStyles.showStatus(
                    lblStatus,
                    "Booking information changed. Check availability again."
            );
        }
    }

    private void updateControlStates() {
        boolean complete = selectedClient() != null
                && selectedRoom() != null
                && dateBooking.getDate() != null
                && timeStart.getTime() != null
                && timeEnd.getTime() != null
                && isPositiveInteger(txtParticipants.getText());

        btnCheckAvailability.setEnabled(complete);
        btnCreateBooking.setEnabled(complete && availabilityVerified);
    }

    private ClientOption selectedClient() {
        Object selected = cboClient.getSelectedItem();
        if (selected instanceof ClientOption client
                && client.clientId() > 0) {
            return client;
        }
        return null;
    }

    private RoomOption selectedRoom() {
        Object selected = cboRoom.getSelectedItem();
        if (selected instanceof RoomOption room && room.roomId() > 0) {
            return room;
        }
        return null;
    }

    private void showFormError(String message, JComponent component) {
        lblFormMessage.setText(message);
        lblFormMessage.setForeground(AppTheme.ERROR);
        SwingStyles.showError(lblStatus, message);
        if (component != null) {
            component.requestFocusInWindow();
        }
    }

    private void showFormSuccess(String message) {
        lblFormMessage.setText(message);
        lblFormMessage.setForeground(AppTheme.SUCCESS);
    }

    private void clearFormMessage() {
        lblFormMessage.setText(" ");
        lblFormMessage.setForeground(AppTheme.TEXT_MUTED);
    }

    private void showDatabaseError(
            String friendlyMessage,
            SQLException exception
    ) {
        exception.printStackTrace();
        SwingStyles.showError(lblStatus, friendlyMessage);
        lblFormMessage.setText(friendlyMessage);
        lblFormMessage.setForeground(AppTheme.ERROR);

        JOptionPane.showMessageDialog(
                this,
                friendlyMessage
                + " Please check the database connection and try again.",
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private static boolean isPositiveInteger(String value) {
        try {
            return Integer.parseInt(value.trim()) > 0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private static String blankAsDash(String value) {
        return value == null || value.isBlank() ? "-" : value.trim();
    }

    private static String htmlValue(String value) {
        return "<html><body style='width:180px'>"
                + escapeHtml(value)
                + "</body></html>";
    }

    private static String escapeHtml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    /** Called whenever MainJframe displays this CardLayout screen. */
    public void refreshData() {
        loadReferenceData(true);
    }

    private record BookingInput(
            ClientOption client,
            RoomOption room,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            int participants
    ) {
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
