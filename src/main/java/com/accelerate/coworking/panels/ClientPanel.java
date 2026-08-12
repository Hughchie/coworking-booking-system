package com.accelerate.coworking.panels;

import com.accelerate.coworking.MainJframe;
import com.accelerate.coworking.manager.ClientManager;
import com.accelerate.coworking.manager.ClientManager.BookingHistory;
import com.accelerate.coworking.manager.ClientManager.ClientDetails;
import com.accelerate.coworking.manager.ClientManager.ClientSummary;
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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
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
 * Database-backed Client Management panel.
 *
 * Client records and booking history are loaded from MySQL through
 * {@link ClientManager}. The panel keeps the approved Stitch layout while
 * using persistent create, update, archive, search, and refresh operations.
 */
public class ClientPanel extends JPanel {

    private static final String HISTORY_EMPTY_CARD = "history-empty";
    private static final String HISTORY_TABLE_CARD = "history-table";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
            Pattern.CASE_INSENSITIVE
    );
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a");

    private final MainJframe mainFrame;
    private final ClientManager clientManager = new ClientManager();

    private final JLabel lblTitle = new JLabel("Client Management");
    private final JLabel lblSubtitle = new JLabel(
            "Register, update, search, and archive client records."
    );

    private final JTextField txtClientID = new JTextField("Auto-generated");
    private final JTextField txtFirstName = new JTextField();
    private final JTextField txtLastName = new JTextField();
    private final JTextField txtContactNumber = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtCompany = new JTextField();
    private final JTextArea txtAddress = new JTextArea(3, 20);
    private final JComboBox<String> cboStatus = new JComboBox<>(
            new String[]{"Active", "Archived"}
    );
    private final JLabel lblFormError = new JLabel(" ");

    private final JButton btnClear = new JButton("Clear");
    private final JButton btnSave = new JButton("Save Client");
    private final JButton btnUpdate = new JButton("Update Client");
    private final JButton btnArchive = new JButton("Archive Client");

    private final JTextField txtSearch = new JTextField();
    private final JComboBox<String> cboStatusFilter = new JComboBox<>(
            new String[]{"All Status", "Active", "Archived"}
    );
    private final JButton btnSearch = new JButton("Search");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JLabel lblTotal = new JLabel("Total: 0");

    private final DefaultTableModel clientTableModel = new DefaultTableModel(
            new String[]{
                "Client ID",
                "Client Name",
                "Contact Number",
                "Email",
                "Company",
                "Status",
                "Registered Date",
                "Registered By"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblClients = new JTable(clientTableModel);
    private final JScrollPane scrClients = new JScrollPane(tblClients);
    private final TableRowSorter<DefaultTableModel> clientSorter =
            new TableRowSorter<>(clientTableModel);

    private final DefaultTableModel historyTableModel = new DefaultTableModel(
            new String[]{
                "Booking ID",
                "Room",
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
    private final JTable tblBookingHistory = new JTable(historyTableModel);
    private final JScrollPane scrBookingHistory =
            new JScrollPane(tblBookingHistory);
    private final CardLayout historyCardLayout = new CardLayout();
    private final JPanel pnlHistoryContent = new JPanel(historyCardLayout);
    private final JLabel lblHistoryTitle = new JLabel(
            "Selected Client Booking History"
    );
    private final JLabel lblHistoryEmpty = new JLabel(
            "Select a client record to view booking history.",
            SwingConstants.CENTER
    );

    private final JLabel lblStatus = new JLabel(
            "Ready. Select a client record or enter new client information."
    );

    private int selectedModelRow = -1;
    private int selectedClientId = -1;

    public ClientPanel(MainJframe mainFrame) {
        this.mainFrame = mainFrame;
        initializePanel();
        configureEvents();
        clearForm(false);
        loadClientsFromDatabase("", "All Status");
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
        configureClientTable();
        configureHistoryTable();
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
        gbc.weightx = 0.36;
        gbc.insets = new Insets(0, 0, 0, AppTheme.SECTION_GAP / 2);
        main.add(createClientInformationCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.64;
        gbc.insets = new Insets(0, AppTheme.SECTION_GAP / 2, 0, 0);
        main.add(createRightColumn(), gbc);

        return main;
    }

    private JPanel createClientInformationCard() {
        JPanel card = createCard("Client Information");
        card.setMinimumSize(new Dimension(310, 520));
        card.setPreferredSize(new Dimension(350, 620));

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setBackground(AppTheme.SURFACE);
        body.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));

        fields.add(createField("Client ID", txtClientID, false));
        fields.add(Box.createVerticalStrut(5));
        fields.add(createNameRow());
        fields.add(Box.createVerticalStrut(5));
        fields.add(createField("Contact Number *", txtContactNumber, true));
        fields.add(Box.createVerticalStrut(5));
        fields.add(createField("Email Address", txtEmail, true));
        fields.add(Box.createVerticalStrut(5));
        fields.add(createField("Company", txtCompany, true));
        fields.add(Box.createVerticalStrut(5));
        fields.add(createAddressField());
        fields.add(Box.createVerticalStrut(5));
        fields.add(createComboField("Status", cboStatus));

        JScrollPane formScroll = new JScrollPane(fields);
        formScroll.setBorder(null);
        formScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        formScroll.getVerticalScrollBar().setUnitIncrement(12);
        formScroll.getViewport().setBackground(AppTheme.SURFACE);

        JPanel actions = new JPanel(new BorderLayout(0, 8));
        actions.setOpaque(false);

        lblFormError.setFont(AppTheme.STATUS_FONT);
        lblFormError.setForeground(AppTheme.ERROR);
        lblFormError.setPreferredSize(new Dimension(10, 18));

        JPanel buttonGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonGrid.setOpaque(false);
        buttonGrid.add(btnClear);
        buttonGrid.add(btnSave);
        buttonGrid.add(btnUpdate);
        buttonGrid.add(btnArchive);

        actions.add(lblFormError, BorderLayout.NORTH);
        actions.add(buttonGrid, BorderLayout.CENTER);

        body.add(formScroll, BorderLayout.CENTER);
        body.add(actions, BorderLayout.SOUTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createNameRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        row.add(createField("First Name *", txtFirstName, true));
        row.add(createField("Last Name *", txtLastName, true));
        return row;
    }

    private JPanel createField(
            String labelText,
            JTextField field,
            boolean editable
    ) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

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

    private JPanel createAddressField() {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));

        JLabel label = new JLabel("Address");
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(11f));
        label.setForeground(AppTheme.TEXT_MUTED);

        txtAddress.setFont(AppTheme.BODY_FONT);
        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);
        txtAddress.setBorder(new EmptyBorder(6, 8, 6, 8));

        JScrollPane scroll = new JScrollPane(txtAddress);
        scroll.setPreferredSize(new Dimension(100, 64));
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        panel.add(label, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createComboField(
            String labelText,
            JComboBox<String> comboBox
    ) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        JLabel label = new JLabel(labelText);
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(11f));
        label.setForeground(AppTheme.TEXT_MUTED);
        SwingStyles.styleInput(comboBox);

        panel.add(label, BorderLayout.NORTH);
        panel.add(comboBox, BorderLayout.CENTER);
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
        right.add(createClientRecordsCard(), gbc);

        gbc.gridy = 1;
        gbc.weighty = 0.40;
        gbc.insets = new Insets(AppTheme.SECTION_GAP / 2, 0, 0, 0);
        right.add(createBookingHistoryCard(), gbc);

        return right;
    }

    private JPanel createClientRecordsCard() {
        JPanel card = createCardWithRightLabel("Client Records", lblTotal);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setBackground(AppTheme.SURFACE);
        body.setBorder(new EmptyBorder(10, 10, 10, 10));
        body.add(createSearchRow(), BorderLayout.NORTH);
        body.add(scrClients, BorderLayout.CENTER);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createSearchRow() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);

        txtSearch.setToolTipText(
                "Search name, company, email, contact number, or client ID"
        );
        txtSearch.putClientProperty(
                "JTextField.placeholderText",
                "Search name, company, email, or contact number"
        );
        SwingStyles.styleInput(txtSearch);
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
        cboStatusFilter.setPreferredSize(new Dimension(120, 35));
        row.add(cboStatusFilter, gbc);

        gbc.gridx = 2;
        btnSearch.setPreferredSize(new Dimension(100, 35));
        row.add(btnSearch, gbc);

        gbc.gridx = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        btnRefresh.setPreferredSize(new Dimension(35, 35));
        btnRefresh.setMinimumSize(new Dimension(35, 35));
        btnRefresh.setToolTipText("Refresh client records");
        row.add(btnRefresh, gbc);

        return row;
    }

    private JPanel createBookingHistoryCard() {
        JPanel card = createCard(null);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BACKGROUND);
        header.setBorder(new EmptyBorder(10, 12, 10, 12));
        lblHistoryTitle.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(12f));
        lblHistoryTitle.setForeground(AppTheme.PRIMARY_DARK);
        header.add(lblHistoryTitle, BorderLayout.WEST);

        JPanel emptyPanel = new JPanel(new GridBagLayout());
        emptyPanel.setBackground(AppTheme.BACKGROUND);
        emptyPanel.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        JPanel emptyContent = new JPanel();
        emptyContent.setOpaque(false);
        emptyContent.setLayout(new BoxLayout(emptyContent, BoxLayout.Y_AXIS));

        lblHistoryEmpty.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblHistoryEmpty.setFont(AppTheme.BODY_FONT.deriveFont(Font.ITALIC));
        lblHistoryEmpty.setForeground(AppTheme.TEXT_MUTED);

        emptyContent.add(lblHistoryEmpty);
        emptyPanel.add(emptyContent);

        pnlHistoryContent.setOpaque(false);
        pnlHistoryContent.add(emptyPanel, HISTORY_EMPTY_CARD);
        pnlHistoryContent.add(scrBookingHistory, HISTORY_TABLE_CARD);
        historyCardLayout.show(pnlHistoryContent, HISTORY_EMPTY_CARD);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(AppTheme.SURFACE);
        body.setBorder(new EmptyBorder(10, 10, 10, 10));
        body.add(pnlHistoryContent, BorderLayout.CENTER);

        card.add(header, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createStatusBar() {
        JPanel statusPanel =
                new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));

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
        txtClientID.setFocusable(false);
        txtClientID.setHorizontalAlignment(SwingConstants.LEFT);
        txtAddress.setTabSize(4);

        ((AbstractDocument) txtContactNumber.getDocument())
                .setDocumentFilter(new ContactNumberFilter());
    }

    private void configureButtons() {
        SwingStyles.styleSecondaryButton(btnClear);
        SwingStyles.stylePrimaryButton(btnSave);
        SwingStyles.stylePrimaryButton(btnUpdate);
        SwingStyles.styleDangerButton(btnArchive);
        SwingStyles.stylePrimaryButton(btnSearch);
        SwingStyles.styleSecondaryButton(btnRefresh);

        JButton[] formButtons = {btnClear, btnSave, btnUpdate, btnArchive};
        for (JButton button : formButtons) {
            button.setPreferredSize(new Dimension(120, 35));
        }

        btnSearch.setPreferredSize(new Dimension(100, 35));
        btnRefresh.setIcon(null);
        btnRefresh.setText("Refresh");
        btnRefresh.setMargin(new Insets(0, 0, 0, 0));
    }

    private void configureClientTable() {
        SwingStyles.styleTable(tblClients, scrClients);
        tblClients.setRowSorter(clientSorter);
        tblClients.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblClients.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        TableColumnModel columns = tblClients.getColumnModel();
        int[] widths = {120, 145, 130, 205, 120, 90, 115, 110};
        for (int i = 0; i < widths.length; i++) {
            columns.getColumn(i).setPreferredWidth(widths[i]);
        }
        columns.getColumn(5).setCellRenderer(new StatusBadgeRenderer());
        scrClients.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
    }

    private void configureHistoryTable() {
        SwingStyles.styleTable(tblBookingHistory, scrBookingHistory);
        tblBookingHistory.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblBookingHistory.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        TableColumnModel columns = tblBookingHistory.getColumnModel();
        int[] widths = {115, 135, 115, 100, 100, 95, 100};
        for (int i = 0; i < widths.length; i++) {
            columns.getColumn(i).setPreferredWidth(widths[i]);
        }
        columns.getColumn(5).setCellRenderer(new CenterRenderer());
        columns.getColumn(6).setCellRenderer(new StatusBadgeRenderer());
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

        txtFirstName.getDocument().addDocumentListener(formListener);
        txtLastName.getDocument().addDocumentListener(formListener);
        txtContactNumber.getDocument().addDocumentListener(formListener);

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

        cboStatusFilter.addActionListener(event -> updateSearchButtonState());
        btnSearch.addActionListener(event -> applyFilters());
        txtSearch.addActionListener(event -> {
            if (btnSearch.isEnabled()) {
                applyFilters();
            }
        });
        btnRefresh.addActionListener(event -> refreshTableView());
        btnClear.addActionListener(event -> clearForm(true));
        btnSave.addActionListener(event -> saveClient());
        btnUpdate.addActionListener(event -> updateClient());
        btnArchive.addActionListener(event -> archiveClient());

        tblClients.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                loadSelectedClient();
            }
        });
    }

    private boolean loadClientsFromDatabase(String query, String status) {
        try {
            List<ClientSummary> clients =
                    clientManager.findClients(query, status);

            clientTableModel.setRowCount(0);

            for (ClientSummary client : clients) {
                clientTableModel.addRow(new Object[]{
                    client.displayId(),
                    client.fullName(),
                    client.contactNumber(),
                    blankAsDash(client.email()),
                    blankAsDash(client.company()),
                    client.status(),
                    DATE_FORMAT.format(client.registeredDate()),
                    blankAsDash(client.registeredBy())
                });
            }

            updateTotalLabel();
            return true;
        } catch (SQLException ex) {
            showDatabaseError("load client records", ex);
            return false;
        }
    }

    private void applyFilters() {
        String query = txtSearch.getText().trim();
        String status = String.valueOf(cboStatusFilter.getSelectedItem());

        clearForm(false);

        if (!loadClientsFromDatabase(query, status)) {
            return;
        }

        if (clientTableModel.getRowCount() == 0) {
            SwingStyles.showStatus(lblStatus, "No matching clients found.");
        } else {
            SwingStyles.showStatus(
                    lblStatus,
                    "Filters applied. " + clientTableModel.getRowCount()
                    + " client record(s) displayed."
            );
        }
    }

    private void refreshTableView() {
        txtSearch.setText("");
        cboStatusFilter.setSelectedItem("All Status");
        clearForm(false);

        if (loadClientsFromDatabase("", "All Status")) {
            SwingStyles.showStatus(lblStatus, "Client records refreshed.");
        }
    }

    private void loadSelectedClient() {
        int viewRow = tblClients.getSelectedRow();

        if (viewRow < 0) {
            selectedModelRow = -1;
            selectedClientId = -1;
            updateControlStates();
            clearHistory();
            return;
        }

        selectedModelRow = tblClients.convertRowIndexToModel(viewRow);
        selectedClientId = parseNumericId(valueAt(selectedModelRow, 0));

        if (selectedClientId < 0) {
            showFormErrorMessage("The selected client ID is invalid.");
            return;
        }

        try {
            ClientDetails client = clientManager.findById(selectedClientId)
                    .orElseThrow(() -> new SQLException(
                            "The selected client record no longer exists."
                    ));

            txtClientID.setText(formatClientId(
                    client.clientId(),
                    client.registeredDate()
            ));
            txtFirstName.setText(client.firstName());
            txtLastName.setText(client.lastName());
            txtContactNumber.setText(client.contactNumber());
            txtEmail.setText(client.email());
            txtCompany.setText(client.company());
            txtAddress.setText(client.address());
            cboStatus.setSelectedItem(client.status());
            lblFormError.setText(" ");

            loadBookingHistory(
                    client.clientId(),
                    client.firstName() + " " + client.lastName()
            );

            updateControlStates();
            SwingStyles.showStatus(
                    lblStatus,
                    "Selected client: "
                    + client.firstName()
                    + " "
                    + client.lastName()
                    + " ("
                    + txtClientID.getText()
                    + ")."
            );
        } catch (SQLException ex) {
            showDatabaseError("load the selected client", ex);
            clearForm(false);
        }
    }

    private void saveClient() {
        if (!validateForm(-1)) {
            return;
        }

        try {
            clientManager.createClient(
                    txtFirstName.getText(),
                    txtLastName.getText(),
                    txtContactNumber.getText(),
                    txtEmail.getText(),
                    txtCompany.getText(),
                    txtAddress.getText(),
                    String.valueOf(cboStatus.getSelectedItem()),
                    currentUserDisplay()
            );

            txtSearch.setText("");
            cboStatusFilter.setSelectedItem("All Status");
            clearForm(false);
            loadClientsFromDatabase("", "All Status");
            SwingStyles.showSuccess(lblStatus, "Client registered successfully.");
        } catch (SQLException ex) {
            showDatabaseError("save the client", ex);
        }
    }

    private void updateClient() {
        if (selectedClientId < 0 || !validateForm(selectedClientId)) {
            return;
        }

        int clientId = selectedClientId;

        try {
            boolean updated = clientManager.updateClient(
                    clientId,
                    txtFirstName.getText(),
                    txtLastName.getText(),
                    txtContactNumber.getText(),
                    txtEmail.getText(),
                    txtCompany.getText(),
                    txtAddress.getText(),
                    String.valueOf(cboStatus.getSelectedItem())
            );

            if (!updated) {
                throw new SQLException(
                        "The client record was not updated because it no longer exists."
                );
            }

            loadClientsFromDatabase(
                    txtSearch.getText().trim(),
                    String.valueOf(cboStatusFilter.getSelectedItem())
            );
            selectClientRowById(clientId);
            SwingStyles.showSuccess(
                    lblStatus,
                    "Client information updated successfully."
            );
        } catch (SQLException ex) {
            showDatabaseError("update the client", ex);
        }
    }

    private void archiveClient() {
        if (selectedClientId < 0) {
            return;
        }

        String clientName = fullNameFromForm();

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Archive " + clientName + "? The record and booking history "
                + "will be retained.",
                "Archive Client",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean archived = clientManager.archiveClient(selectedClientId);

            if (!archived) {
                throw new SQLException(
                        "The client record was not archived because it no longer exists."
                );
            }

            clearForm(false);
            loadClientsFromDatabase(
                    txtSearch.getText().trim(),
                    String.valueOf(cboStatusFilter.getSelectedItem())
            );
            SwingStyles.showSuccess(lblStatus, "Client archived successfully.");
        } catch (SQLException ex) {
            showDatabaseError("archive the client", ex);
        }
    }

    private boolean validateForm(int ignoredClientId) {
        String firstName = txtFirstName.getText().trim();
        String lastName = txtLastName.getText().trim();
        String contact = txtContactNumber.getText().trim();
        String email = txtEmail.getText().trim();

        if (firstName.isBlank()) {
            showFormError("First name is required.", txtFirstName);
            return false;
        }

        if (lastName.isBlank()) {
            showFormError("Last name is required.", txtLastName);
            return false;
        }

        if (contact.isBlank()) {
            showFormError("Contact number is required.", txtContactNumber);
            return false;
        }

        String contactDigits = normalizeContact(contact);

        if (contactDigits.length() < 7 || contactDigits.length() > 15) {
            showFormError(
                    "Contact number must contain 7 to 15 digits.",
                    txtContactNumber
            );
            return false;
        }

        if (!email.isBlank() && !EMAIL_PATTERN.matcher(email).matches()) {
            showFormError("Enter a valid email address.", txtEmail);
            return false;
        }

        try {
            if (clientManager.contactExists(contactDigits, ignoredClientId)) {
                showFormError(
                        "This contact number is already registered.",
                        txtContactNumber
                );
                return false;
            }

            if (clientManager.emailExists(email, ignoredClientId)) {
                showFormError(
                        "This email address is already registered.",
                        txtEmail
                );
                return false;
            }
        } catch (SQLException ex) {
            showDatabaseError("validate the client information", ex);
            return false;
        }

        lblFormError.setText(" ");
        return true;
    }

    private void showFormError(String message, JTextField field) {
        lblFormError.setText(message);
        lblFormError.setForeground(AppTheme.ERROR);
        field.requestFocusInWindow();
    }

    private void showFormErrorMessage(String message) {
        lblFormError.setText(message);
        lblFormError.setForeground(AppTheme.ERROR);
    }

    private void clearForm(boolean showMessage) {
        selectedModelRow = -1;
        selectedClientId = -1;
        tblClients.clearSelection();
        txtClientID.setText("Auto-generated");
        txtFirstName.setText("");
        txtLastName.setText("");
        txtContactNumber.setText("");
        txtEmail.setText("");
        txtCompany.setText("");
        txtAddress.setText("");
        cboStatus.setSelectedItem("Active");
        lblFormError.setText(" ");
        clearHistory();
        updateControlStates();

        if (showMessage) {
            SwingStyles.showStatus(
                    lblStatus,
                    "Ready. Enter new client information."
            );
        }
    }

    private void clearHistory() {
        historyTableModel.setRowCount(0);
        lblHistoryTitle.setText("Selected Client Booking History");
        lblHistoryEmpty.setText(
                "Select a client record to view booking history."
        );
        historyCardLayout.show(pnlHistoryContent, HISTORY_EMPTY_CARD);
    }

    private void loadBookingHistory(int clientId, String clientName) {
        historyTableModel.setRowCount(0);
        lblHistoryTitle.setText(
                "Selected Client Booking History — " + clientName
        );

        try {
            List<BookingHistory> rows =
                    clientManager.findBookingHistory(clientId);

            if (rows.isEmpty()) {
                lblHistoryEmpty.setText(
                        "No booking history found for this client."
                );
                historyCardLayout.show(
                        pnlHistoryContent,
                        HISTORY_EMPTY_CARD
                );
                return;
            }

            for (BookingHistory row : rows) {
                historyTableModel.addRow(new Object[]{
                    row.displayId(),
                    row.roomName(),
                    DATE_FORMAT.format(row.bookingDate()),
                    TIME_FORMAT.format(row.startTime()),
                    TIME_FORMAT.format(row.endTime()),
                    row.participants(),
                    row.status()
                });
            }

            historyCardLayout.show(
                    pnlHistoryContent,
                    HISTORY_TABLE_CARD
            );
        } catch (SQLException ex) {
            lblHistoryEmpty.setText(
                    "Unable to load booking history."
            );
            historyCardLayout.show(
                    pnlHistoryContent,
                    HISTORY_EMPTY_CARD
            );
            showDatabaseError("load booking history", ex);
        }
    }

    private void updateControlStates() {
        boolean requiredFieldsComplete =
                !txtFirstName.getText().trim().isBlank()
                && !txtLastName.getText().trim().isBlank()
                && !txtContactNumber.getText().trim().isBlank();

        boolean hasSelection =
                selectedModelRow >= 0 && selectedClientId >= 0;

        boolean isActiveSelection = hasSelection
                && "Active".equalsIgnoreCase(
                        String.valueOf(cboStatus.getSelectedItem())
                );

        btnSave.setEnabled(!hasSelection && requiredFieldsComplete);
        btnUpdate.setEnabled(hasSelection && requiredFieldsComplete);
        btnArchive.setEnabled(isActiveSelection);
        updateSearchButtonState();
    }

    private void updateSearchButtonState() {
        boolean hasQuery = !txtSearch.getText().trim().isBlank();
        boolean hasStatusFilter = !"All Status".equals(
                String.valueOf(cboStatusFilter.getSelectedItem())
        );
        btnSearch.setEnabled(hasQuery || hasStatusFilter);
    }

    private void updateTotalLabel() {
        lblTotal.setText("Total: " + clientTableModel.getRowCount());
    }

    private void selectClientRowById(int clientId) {
        for (int modelRow = 0;
                modelRow < clientTableModel.getRowCount();
                modelRow++) {

            if (parseNumericId(valueAt(modelRow, 0)) == clientId) {
                int viewRow = tblClients.convertRowIndexToView(modelRow);

                if (viewRow >= 0) {
                    tblClients.setRowSelectionInterval(viewRow, viewRow);
                    tblClients.scrollRectToVisible(
                            tblClients.getCellRect(viewRow, 0, true)
                    );
                }
                return;
            }
        }

        clearForm(false);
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
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private String formatClientId(int clientId, LocalDate registeredDate) {
        return String.format(
                "CL-%d-%03d",
                registeredDate.getYear(),
                clientId
        );
    }

    private String valueAt(int row, int column) {
        Object value = clientTableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private String fullNameFromForm() {
        return (txtFirstName.getText().trim()
                + " "
                + txtLastName.getText().trim()).trim();
    }

    private String blankAsDash(String text) {
        String value = text == null ? "" : text.trim();
        return value.isBlank() ? "—" : value;
    }

    private String normalizeContact(String contact) {
        return contact == null ? "" : contact.replaceAll("\\D", "");
    }

    private String currentUserDisplay() {
        if (mainFrame == null || mainFrame.getCurrentUserRole() == null) {
            return "Current Staff";
        }

        String role = mainFrame.getCurrentUserRole();

        if ("ADMIN".equalsIgnoreCase(role)) {
            return "Administrator";
        }

        return "Staff";
    }

    private void showDatabaseError(String action, SQLException exception) {
        String message = "Unable to " + action + ".\n\n"
                + exception.getMessage();

        SwingStyles.showError(
                lblStatus,
                "Database error. Unable to " + action + "."
        );

        JOptionPane.showMessageDialog(
                this,
                message,
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Called by MainJframe whenever this CardLayout screen becomes visible.
     */
    public void refreshData() {
        clearForm(false);
        loadClientsFromDatabase(
                txtSearch.getText().trim(),
                String.valueOf(cboStatusFilter.getSelectedItem())
        );
        updateControlStates();
    }

    private static final class ContactNumberFilter extends DocumentFilter {

        private static final int MAX_LENGTH = 25;

        @Override
        public void insertString(
                FilterBypass filterBypass,
                int offset,
                String text,
                AttributeSet attributes
        ) throws BadLocationException {

            replace(
                    filterBypass,
                    offset,
                    0,
                    text,
                    attributes
            );
        }

        @Override
        public void replace(
                FilterBypass filterBypass,
                int offset,
                int length,
                String text,
                AttributeSet attributes
        ) throws BadLocationException {

            if (text == null) {
                return;
            }

            String currentText = filterBypass.getDocument().getText(
                    0,
                    filterBypass.getDocument().getLength()
            );

            String newText =
                    currentText.substring(0, offset)
                    + text
                    + currentText.substring(offset + length);

            boolean valid =
                    newText.matches("\\+?[0-9()\\-\\s]*")
                    && newText.length() <= MAX_LENGTH;

            if (valid) {
                filterBypass.replace(
                        offset,
                        length,
                        text,
                        attributes
                );
            }
        }
    }

    private static final class CenterRenderer
            extends DefaultTableCellRenderer {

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
                case "Active" -> {
                    badge.setBackground(new Color(0xE8, 0xF5, 0xE9));
                    badge.setForeground(AppTheme.SUCCESS);
                    badge.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                    new Color(0xA5, 0xD6, 0xA7)
                            ),
                            new EmptyBorder(2, 7, 2, 7)
                    ));
                }
                case "Archived", "Completed" -> {
                    badge.setBackground(AppTheme.COMPLETED_BG);
                    badge.setForeground(AppTheme.COMPLETED_FG);
                    badge.setBorder(new EmptyBorder(3, 8, 3, 8));
                }
                case "Confirmed" -> {
                    badge.setBackground(AppTheme.CONFIRMED_BG);
                    badge.setForeground(AppTheme.CONFIRMED_FG);
                    badge.setBorder(new EmptyBorder(3, 8, 3, 8));
                }
                case "Pending" -> {
                    badge.setBackground(AppTheme.PENDING_BG);
                    badge.setForeground(AppTheme.PENDING_FG);
                    badge.setBorder(new EmptyBorder(3, 8, 3, 8));
                }
                case "Cancelled" -> {
                    badge.setBackground(AppTheme.CANCELLED_BG);
                    badge.setForeground(AppTheme.CANCELLED_FG);
                    badge.setBorder(new EmptyBorder(3, 8, 3, 8));
                }
                default -> {
                    badge.setBackground(AppTheme.TABLE_HEADER);
                    badge.setForeground(AppTheme.TEXT_MUTED);
                    badge.setBorder(new EmptyBorder(3, 8, 3, 8));
                }
            }
            return this;
        }
    }
}