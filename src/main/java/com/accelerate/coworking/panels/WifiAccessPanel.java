package com.accelerate.coworking.panels;

import com.accelerate.coworking.MainJframe;
import com.accelerate.coworking.manager.WifiAccessManager;
import com.accelerate.coworking.manager.WifiAccessManager.AccessRecord;
import com.accelerate.coworking.manager.WifiAccessManager.ActionResult;
import com.accelerate.coworking.manager.WifiAccessManager.BookingOption;
import com.accelerate.coworking.manager.WifiAccessManager.ClientOption;
import com.accelerate.coworking.ui.AppTheme;
import com.accelerate.coworking.ui.SwingStyles;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;

/**
 * Generates, extends, revokes, searches, and displays temporary Wi-Fi access
 * sessions stored in MySQL.
 */
public class WifiAccessPanel extends JPanel {

    private static final String RECORDS_EMPTY_CARD = "records-empty";
    private static final String RECORDS_TABLE_CARD = "records-table";
    private static final String DETAILS_EMPTY_CARD = "details-empty";
    private static final String DETAILS_VALUE_CARD = "details-values";

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a");

    private final MainJframe mainFrame;
    private final WifiAccessManager wifiManager = new WifiAccessManager();

    private final JLabel lblTitle = new JLabel("Wi-Fi Access Management");
    private final JLabel lblSubtitle = new JLabel(
            "Generate, monitor, extend, and revoke temporary Wi-Fi access sessions."
    );

    private final JTextField txtAccessID =
            new JTextField("Auto-generated");
    private final JComboBox<ClientOption> cboClient = new JComboBox<>();
    private final JComboBox<BookingOption> cboBooking = new JComboBox<>();
    private final JTextField txtValidityPeriod =
            new JTextField("3 Hours");
    private final JTextField txtStartTime =
            new JTextField("Starts immediately");
    private final JTextField txtExpiryTime =
            new JTextField("Calculated automatically");
    private final JTextField txtUsername =
            new JTextField("Generated automatically");
    private final JTextField txtPassword =
            new JTextField("Generated automatically");
    private final JLabel lblFormMessage = new JLabel(" ");

    private final JButton btnClear = new JButton("Clear");
    private final JButton btnGenerate = new JButton("Generate Access");
    private final JButton btnExtend = new JButton("Extend Session");
    private final JButton btnRevoke = new JButton("Revoke Access");
    private final JButton btnCopyCredentials = new JButton("Copy Credentials");

    private final JTextField txtSearch = new JTextField();
    private final JComboBox<String> cboStatusFilter = new JComboBox<>(
            new String[]{"All Statuses", "Active", "Expired", "Revoked"}
    );
    private final JComboBox<String> cboSessionFilter = new JComboBox<>(
            new String[]{"All Sessions", "Current", "Expired"}
    );
    private final JButton btnSearch = new JButton("Search");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JLabel lblTotal = new JLabel("Total: 0");

    private final DefaultTableModel accessTableModel = new DefaultTableModel(
            new String[]{
                "Access ID",
                "Client",
                "Linked Booking",
                "Wi-Fi Username",
                "Start Time",
                "Expiry Time",
                "Duration",
                "Status"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tblAccess = new JTable(accessTableModel);
    private final JScrollPane scrAccess = new JScrollPane(tblAccess);
    private final CardLayout recordsCardLayout = new CardLayout();
    private final JPanel pnlRecordsContent = new JPanel(recordsCardLayout);
    private final JLabel lblRecordsEmpty = new JLabel(
            "No Wi-Fi access records found matching the current filters.",
            SwingConstants.CENTER
    );

    private final CardLayout detailsCardLayout = new CardLayout();
    private final JPanel pnlDetailsContent = new JPanel(detailsCardLayout);
    private final JLabel lblDetailsEmpty = new JLabel(
            "Select a Wi-Fi access record to view its details.",
            SwingConstants.CENTER
    );

    private final JLabel lblDetailAccessID = new JLabel("-");
    private final JLabel lblDetailClient = new JLabel("-");
    private final JLabel lblDetailContact = new JLabel("-");
    private final JLabel lblDetailCompany = new JLabel("-");
    private final JLabel lblDetailBooking = new JLabel("-");
    private final JLabel lblDetailUsername = new JLabel("-");
    private final JLabel lblDetailPassword = new JLabel("-");
    private final JLabel lblDetailStart = new JLabel("-");
    private final JLabel lblDetailExpiry = new JLabel("-");
    private final JLabel lblDetailDuration = new JLabel("-");
    private final JLabel lblDetailRemaining = new JLabel("-");
    private final JLabel lblDetailStatus = new JLabel("-");

    private final JLabel lblStatus = new JLabel(
            "Ready. Select a client or Wi-Fi access record."
    );

    private final List<AccessRecord> currentRecords = new ArrayList<>();

    private AccessRecord selectedRecord;
    private Integer pendingBookingId;
    private boolean updatingControls;
    private boolean loadingRecords;
    private final Timer expiryRefreshTimer;
    private final Timer countdownTimer;
    private Integer countdownExpiryRefreshRequestedForId;

    public WifiAccessPanel(MainJframe mainFrame) {
        this.mainFrame = mainFrame;
        expiryRefreshTimer = new Timer(30_000, event -> refreshExpiredSessions());
        expiryRefreshTimer.setRepeats(true);
        countdownTimer = new Timer(1_000, event -> updateRemainingTime());
        countdownTimer.setRepeats(true);
        selectDefaultThreeHourDuration();

        initializePanel();
        configureEvents();
        loadReferenceData(false);
        loadRecords(false, null);
        clearForm(false);
        expiryRefreshTimer.start();
        countdownTimer.start();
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
        configureTable();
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
        // Keep the two columns at a stable ratio from the first paint.
        // GridBagLayout was allowing the empty details card's preferred width
        // to make the left form wider, then shifting the layout only after a
        // record was selected and the details card became larger.
        JPanel main = new JPanel(new FixedRatioColumnsLayout(
                0.31,
                AppTheme.SECTION_GAP
        ));
        main.setOpaque(false);
        main.add(createAccessInformationCard());
        main.add(createRightColumn());
        return main;
    }

    private JPanel createAccessInformationCard() {
        JPanel card = createCard("Wi-Fi Access Information");
        card.setMinimumSize(new Dimension(300, 520));
        card.setPreferredSize(new Dimension(335, 620));

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setBackground(AppTheme.SURFACE);
        body.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));

        fields.add(createField("Access ID", txtAccessID));
        fields.add(Box.createVerticalStrut(6));
        fields.add(createField("Client *", cboClient));
        fields.add(Box.createVerticalStrut(6));
        fields.add(createField("Confirmed Booking", cboBooking));
        fields.add(Box.createVerticalStrut(6));
        fields.add(createField("Validity Period", txtValidityPeriod));
        fields.add(Box.createVerticalStrut(6));
        fields.add(createField("Start Time", txtStartTime));
        fields.add(Box.createVerticalStrut(6));
        fields.add(createField("Expiry Time", txtExpiryTime));
        fields.add(Box.createVerticalStrut(6));
        fields.add(createField("Wi-Fi Username", txtUsername));
        fields.add(Box.createVerticalStrut(6));
        fields.add(createField("Wi-Fi Password", txtPassword));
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
        lblFormMessage.setPreferredSize(new Dimension(10, 36));
        lblFormMessage.setBorder(new EmptyBorder(5, 0, 0, 0));

        JPanel buttonGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonGrid.setOpaque(false);
        buttonGrid.add(btnClear);
        buttonGrid.add(btnGenerate);
        buttonGrid.add(btnExtend);
        buttonGrid.add(btnRevoke);

        actions.add(lblFormMessage, BorderLayout.NORTH);
        actions.add(buttonGrid, BorderLayout.CENTER);

        body.add(fieldsScroll, BorderLayout.CENTER);
        body.add(actions, BorderLayout.SOUTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createField(String labelText, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        JLabel label = new JLabel(labelText);
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(11f));
        label.setForeground(AppTheme.TEXT_MUTED);

        panel.add(label, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRightColumn() {
        // GridBagLayout was still allowing the details card's preferred
        // height to squeeze the records table. Use a fixed vertical ratio so
        // the records section has space for several rows from the first paint.
        JPanel right = new JPanel(new FixedRatioRowsLayout(
                0.43,
                AppTheme.SECTION_GAP
        ));
        right.setOpaque(false);

        JPanel recordsCard = createRecordsCard();
        recordsCard.setMinimumSize(new Dimension(0, 280));

        JPanel detailsCard = createDetailsCard();
        detailsCard.setMinimumSize(new Dimension(0, 250));

        right.add(recordsCard);
        right.add(detailsCard);
        return right;
    }

    private JPanel createRecordsCard() {
        JPanel card = createCardWithRightLabel(
                "Wi-Fi Access Records",
                lblTotal
        );

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setBackground(AppTheme.SURFACE);
        body.setBorder(new EmptyBorder(10, 10, 10, 10));
        body.add(createSearchRow(), BorderLayout.NORTH);

        JPanel emptyPanel = new JPanel(new GridBagLayout());
        emptyPanel.setBackground(AppTheme.SURFACE);
        emptyPanel.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        lblRecordsEmpty.setFont(
                AppTheme.BODY_FONT.deriveFont(Font.ITALIC)
        );
        lblRecordsEmpty.setForeground(AppTheme.TEXT_MUTED);
        emptyPanel.add(lblRecordsEmpty);

        pnlRecordsContent.setOpaque(false);
        pnlRecordsContent.add(emptyPanel, RECORDS_EMPTY_CARD);
        pnlRecordsContent.add(scrAccess, RECORDS_TABLE_CARD);
        recordsCardLayout.show(pnlRecordsContent, RECORDS_EMPTY_CARD);

        body.add(pnlRecordsContent, BorderLayout.CENTER);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createSearchRow() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);

        txtSearch.putClientProperty(
                "JTextField.placeholderText",
                "Search access ID, client, username, or booking..."
        );
        txtSearch.setToolTipText(
                "Search access ID, client, Wi-Fi username, booking ID, or room"
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 8);

        txtSearch.setPreferredSize(new Dimension(170, 35));
        txtSearch.setMinimumSize(new Dimension(130, 35));

        cboStatusFilter.setPrototypeDisplayValue("All Statuses");
        cboStatusFilter.setPreferredSize(new Dimension(120, 35));
        cboStatusFilter.setMinimumSize(new Dimension(120, 35));

        cboSessionFilter.setPrototypeDisplayValue("All Sessions");
        cboSessionFilter.setPreferredSize(new Dimension(120, 35));
        cboSessionFilter.setMinimumSize(new Dimension(120, 35));

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        row.add(txtSearch, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0;
        row.add(cboStatusFilter, gbc);

        gbc.gridx = 2;
        row.add(cboSessionFilter, gbc);

        gbc.gridx = 3;
        row.add(btnSearch, gbc);

        gbc.gridx = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        row.add(btnRefresh, gbc);

        return row;
    }

    private JPanel createDetailsCard() {
        JPanel card = createCard("Selected Wi-Fi Access Details");

        JPanel emptyPanel = new JPanel(new GridBagLayout());
        emptyPanel.setBackground(AppTheme.BACKGROUND);
        lblDetailsEmpty.setFont(
                AppTheme.BODY_FONT.deriveFont(Font.ITALIC)
        );
        lblDetailsEmpty.setForeground(AppTheme.TEXT_MUTED);
        emptyPanel.add(lblDetailsEmpty);

        JPanel detailsPanel = new JPanel(new GridLayout(1, 2, 14, 0));
        detailsPanel.setBackground(AppTheme.SURFACE);
        detailsPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        detailsPanel.add(createDetailGroup(
                "Access Information",
                new String[]{
                    "Access ID:",
                    "Client:",
                    "Contact Number:",
                    "Company:",
                    "Linked Booking:"
                },
                new JLabel[]{
                    lblDetailAccessID,
                    lblDetailClient,
                    lblDetailContact,
                    lblDetailCompany,
                    lblDetailBooking
                }
        ));
        detailsPanel.add(createDetailGroup(
                "Session Information",
                new String[]{
                    "Wi-Fi Username:",
                    "Wi-Fi Password:",
                    "Start Time:",
                    "Expiry Time:",
                    "Duration:",
                    "Time Remaining:",
                    "Status:"
                },
                new JLabel[]{
                    lblDetailUsername,
                    lblDetailPassword,
                    lblDetailStart,
                    lblDetailExpiry,
                    lblDetailDuration,
                    lblDetailRemaining,
                    lblDetailStatus
                }
        ));

        pnlDetailsContent.setOpaque(false);
        pnlDetailsContent.add(emptyPanel, DETAILS_EMPTY_CARD);
        pnlDetailsContent.add(detailsPanel, DETAILS_VALUE_CARD);
        detailsCardLayout.show(pnlDetailsContent, DETAILS_EMPTY_CARD);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(AppTheme.SURFACE);
        body.add(pnlDetailsContent, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        footer.setBackground(AppTheme.SURFACE);
        footer.setBorder(new EmptyBorder(0, 12, 4, 12));
        footer.add(btnCopyCredentials);
        body.add(footer, BorderLayout.SOUTH);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createDetailGroup(
            String title,
            String[] labelTexts,
            JLabel[] values
    ) {
        JPanel group = new JPanel(new GridBagLayout());
        group.setBackground(AppTheme.SURFACE);
        group.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                new EmptyBorder(10, 10, 10, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 10, 0);

        JLabel heading = new JLabel(title);
        heading.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(12f));
        heading.setForeground(AppTheme.PRIMARY_DARK);
        group.add(heading, gbc);

        gbc.gridwidth = 1;
        for (int index = 0; index < labelTexts.length; index++) {
            gbc.gridy++;
            gbc.gridx = 0;
            gbc.weightx = 0;
            gbc.anchor = GridBagConstraints.EAST;
            gbc.insets = new Insets(3, 0, 3, 8);

            JLabel label = new JLabel(labelTexts[index]);
            label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(11f));
            label.setForeground(AppTheme.TEXT_MUTED);
            group.add(label, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.insets = new Insets(3, 0, 3, 0);

            values[index].setFont(AppTheme.BODY_FONT);
            values[index].setForeground(AppTheme.TEXT);
            group.add(values[index], gbc);
        }

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.VERTICAL;
        group.add(Box.createVerticalGlue(), gbc);
        return group;
    }

    private JPanel createStatusBar() {
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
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

        if (title != null) {
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(AppTheme.PRIMARY_DARK);
            header.setBorder(new EmptyBorder(10, 12, 10, 12));

            JLabel label = new JLabel(title);
            label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(12f));
            label.setForeground(Color.WHITE);
            header.add(label, BorderLayout.WEST);
            card.add(header, BorderLayout.NORTH);
        }
        return card;
    }

    private JPanel createCardWithRightLabel(
            String title,
            JLabel rightLabel
    ) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(AppTheme.SURFACE);
        card.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.PRIMARY_DARK);
        header.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel label = new JLabel(title);
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(12f));
        label.setForeground(Color.WHITE);

        rightLabel.setFont(AppTheme.STATUS_FONT.deriveFont(11f));
        rightLabel.setForeground(AppTheme.CONFIRMED_BG);

        header.add(label, BorderLayout.WEST);
        header.add(rightLabel, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);
        return card;
    }

    private void configureFields() {
        JTextField[] readOnlyFields = {
            txtAccessID,
            txtValidityPeriod,
            txtStartTime,
            txtExpiryTime,
            txtUsername,
            txtPassword
        };

        for (JTextField field : readOnlyFields) {
            field.setEditable(false);
            field.setFocusable(false);
            field.setBackground(AppTheme.TABLE_HEADER);
            field.setForeground(AppTheme.TEXT_MUTED);
            SwingStyles.styleInput(field);
        }

        SwingStyles.styleInput(cboClient);
        SwingStyles.styleInput(cboBooking);
        txtValidityPeriod.setToolTipText(
                "Every new Wi-Fi credential is valid for exactly 3 hours."
        );
        SwingStyles.styleInput(txtSearch);
        SwingStyles.styleInput(cboStatusFilter);
        SwingStyles.styleInput(cboSessionFilter);
    }

    private void configureButtons() {
        SwingStyles.styleSecondaryButton(btnClear);
        SwingStyles.stylePrimaryButton(btnGenerate);
        SwingStyles.styleSecondaryButton(btnExtend);
        SwingStyles.styleAccentButton(btnRevoke);
        SwingStyles.styleSecondaryButton(btnCopyCredentials);
        SwingStyles.stylePrimaryButton(btnSearch);
        SwingStyles.styleSecondaryButton(btnRefresh);

        JButton[] formButtons = {
            btnClear,
            btnGenerate,
            btnExtend,
            btnRevoke
        };
        for (JButton button : formButtons) {
            button.setPreferredSize(new Dimension(120, 35));
        }

        Dimension searchActionSize = new Dimension(92, 35);
        btnSearch.setPreferredSize(searchActionSize);
        btnSearch.setMinimumSize(searchActionSize);
        btnRefresh.setPreferredSize(searchActionSize);
        btnRefresh.setMinimumSize(searchActionSize);
        btnCopyCredentials.setPreferredSize(new Dimension(150, 35));

        btnRefresh.setIcon(null);
        btnRefresh.setText("Refresh");
        lblRecordsEmpty.setIcon(null);
        lblDetailsEmpty.setIcon(null);
    }

    private void configureTable() {
        SwingStyles.styleTable(tblAccess, scrAccess);
        tblAccess.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblAccess.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tblAccess.setRowHeight(36);

        // Reserve enough viewport height for the header plus four records.
        // The fixed-row layout above then keeps this space available even
        // while the details card is empty.
        scrAccess.setMinimumSize(new Dimension(0, 170));
        scrAccess.setPreferredSize(new Dimension(0, 180));

        TableColumnModel columns = tblAccess.getColumnModel();
        int[] widths = {100, 130, 150, 120, 135, 135, 80, 80};
        for (int index = 0; index < widths.length; index++) {
            columns.getColumn(index).setPreferredWidth(widths[index]);
        }

        columns.getColumn(6).setCellRenderer(new CenterRenderer());
        columns.getColumn(7).setCellRenderer(new StatusBadgeRenderer());
        scrAccess.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
    }

    private void configureEvents() {
        cboClient.addActionListener(event -> {
            if (updatingControls) {
                return;
            }
            loadBookingOptions(selectedClientId(), null);
            clearGeneratedValues();
            selectedRecord = null;
            tblAccess.clearSelection();
            clearDetails();
            updateControlStates();
        });

        cboBooking.addActionListener(event -> {
            if (!updatingControls) {
                clearGeneratedValues();
                updateControlStates();
            }
        });

        DocumentListener searchListener = new DocumentListener() {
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
        txtSearch.getDocument().addDocumentListener(searchListener);

        btnClear.addActionListener(event -> clearForm(true));
        btnGenerate.addActionListener(event -> generateAccess());
        btnExtend.addActionListener(event -> extendSession());
        btnRevoke.addActionListener(event -> revokeAccess());
        btnCopyCredentials.addActionListener(event -> copySelectedCredentials());
        btnSearch.addActionListener(event -> loadRecords(true, null));
        txtSearch.addActionListener(event -> loadRecords(true, null));
        btnRefresh.addActionListener(event -> refreshTableView());

        tblAccess.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && !loadingRecords) {
                loadSelectedRecord();
            }
        });
    }

    private void loadReferenceData(boolean showMessage) {
        updatingControls = true;
        try {
            cboClient.removeAllItems();
            cboClient.addItem(ClientOption.placeholder());
            for (ClientOption client : wifiManager.findActiveClients()) {
                cboClient.addItem(client);
            }
            cboClient.setSelectedIndex(0);
            loadBookingOptions(0, null);

            if (showMessage) {
                SwingStyles.showStatus(
                        lblStatus,
                        "Client and booking options refreshed."
                );
            }
        } catch (SQLException exception) {
            showDatabaseError(
                    "Unable to load active clients and confirmed bookings.",
                    exception
            );
        } finally {
            updatingControls = false;
        }
    }

    private void loadBookingOptions(int clientId, Integer bookingToSelect) {
        boolean previousUpdating = updatingControls;
        updatingControls = true;

        try {
            cboBooking.removeAllItems();
            cboBooking.addItem(BookingOption.placeholder());

            if (clientId > 0) {
                for (BookingOption booking
                        : wifiManager.findConfirmedBookingsForClient(clientId)) {
                    cboBooking.addItem(booking);
                }
            }

            cboBooking.setSelectedIndex(0);
            if (bookingToSelect != null && bookingToSelect > 0) {
                for (int index = 0; index < cboBooking.getItemCount(); index++) {
                    BookingOption option = cboBooking.getItemAt(index);
                    if (option != null
                            && option.bookingId() == bookingToSelect) {
                        cboBooking.setSelectedIndex(index);
                        break;
                    }
                }
            }
        } catch (SQLException exception) {
            showDatabaseError(
                    "Unable to load the client's confirmed bookings.",
                    exception
            );
        } finally {
            updatingControls = previousUpdating;
        }
    }

    private void loadRecords(boolean showMessage, Integer accessToSelect) {
        loadingRecords = true;
        int rowToSelect = -1;

        try {
            currentRecords.clear();
            currentRecords.addAll(wifiManager.findAccessRecords(
                    txtSearch.getText(),
                    String.valueOf(cboStatusFilter.getSelectedItem()),
                    String.valueOf(cboSessionFilter.getSelectedItem())
            ));

            accessTableModel.setRowCount(0);
            for (AccessRecord record : currentRecords) {
                accessTableModel.addRow(new Object[]{
                    record.displayId(),
                    record.clientName(),
                    record.linkedBookingText(),
                    record.wifiUsername(),
                    DATE_TIME_FORMAT.format(record.startTime()),
                    DATE_TIME_FORMAT.format(record.expiryTime()),
                    formatDuration(record.durationMinutes()),
                    record.status()
                });
            }

            lblTotal.setText("Total: " + currentRecords.size());

            if (currentRecords.isEmpty()) {
                recordsCardLayout.show(
                        pnlRecordsContent,
                        RECORDS_EMPTY_CARD
                );
            } else {
                recordsCardLayout.show(
                        pnlRecordsContent,
                        RECORDS_TABLE_CARD
                );
            }

            tblAccess.clearSelection();
            tblAccess.getSelectionModel().setAnchorSelectionIndex(-1);
            tblAccess.getSelectionModel().setLeadSelectionIndex(-1);
            clearDetails();

            if (accessToSelect != null && accessToSelect > 0) {
                for (int index = 0; index < currentRecords.size(); index++) {
                    if (currentRecords.get(index).accessId() == accessToSelect) {
                        rowToSelect = index;
                        break;
                    }
                }
            }

            pnlRecordsContent.revalidate();
            pnlRecordsContent.repaint();

            if (showMessage) {
                String message = currentRecords.isEmpty()
                        ? "No matching Wi-Fi access records found."
                        : "Wi-Fi access records refreshed."
                        + " " + currentRecords.size() + " record(s) displayed.";
                SwingStyles.showStatus(lblStatus, message);
            }
        } catch (SQLException exception) {
            showDatabaseError(
                    "Unable to load Wi-Fi access records.",
                    exception
            );
        } finally {
            loadingRecords = false;
        }

        if (rowToSelect >= 0 && rowToSelect < currentRecords.size()) {
            tblAccess.setRowSelectionInterval(rowToSelect, rowToSelect);
            tblAccess.scrollRectToVisible(
                    tblAccess.getCellRect(rowToSelect, 0, true)
            );
            loadSelectedRecord();
        }
    }

    private void generateAccess() {
        ClientOption client = selectedClient();

        if (client == null || client.clientId() <= 0) {
            showFormError("Select an Active client.", cboClient);
            return;
        }

        // Project rule: every newly generated credential is valid for exactly
        // three hours from activation. Staff do not enter this manually.
        final int durationMinutes = 180;
        selectDefaultThreeHourDuration();

        BookingOption booking = selectedBooking();
        Integer bookingId = booking == null || booking.bookingId() <= 0
                ? null
                : booking.bookingId();

        try {
            ActionResult result = wifiManager.createAccess(
                    client.clientId(),
                    bookingId,
                    durationMinutes
            );

            if (!result.success()) {
                showFormError(result.message(), cboClient);
                return;
            }

            loadRecords(false, result.accessId());
            SwingStyles.showSuccess(lblStatus, result.message());
        } catch (SQLException exception) {
            showDatabaseError("Unable to generate Wi-Fi access.", exception);
        }
    }

    private void extendSession() {
        if (selectedRecord == null) {
            return;
        }

        int remaining = selectedRecord.remainingExtensionMinutes();
        List<ExtensionOption> options = new ArrayList<>();
        int[] candidates = {30, 60, 90, 120};
        for (int minutes : candidates) {
            if (minutes <= remaining) {
                options.add(new ExtensionOption(
                        "Extend by " + formatDuration(minutes),
                        minutes
                ));
            }
        }

        if (options.isEmpty()) {
            showFormError(
                    "This session has already reached the 3-hour maximum.",
                    btnExtend
            );
            return;
        }

        ExtensionOption selected = (ExtensionOption) JOptionPane.showInputDialog(
                this,
                "Select an extension. The total session cannot exceed 3 hours.",
                "Extend Wi-Fi Session",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options.toArray(),
                options.get(0)
        );

        if (selected == null) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Extend " + selectedRecord.displayId() + " by "
                + formatDuration(selected.minutes()) + "?",
                "Confirm Session Extension",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            ActionResult result = wifiManager.extendSession(
                    selectedRecord.accessId(),
                    selected.minutes(),
                    currentUserDisplay()
            );

            if (!result.success()) {
                showFormError(result.message(), btnExtend);
                loadRecords(false, selectedRecord.accessId());
                return;
            }

            loadRecords(false, result.accessId());
            SwingStyles.showSuccess(lblStatus, result.message());
        } catch (SQLException exception) {
            showDatabaseError("Unable to extend the Wi-Fi session.", exception);
        }
    }

    private void revokeAccess() {
        if (selectedRecord == null) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Revoke Wi-Fi access " + selectedRecord.displayId()
                + " for " + selectedRecord.clientName() + "?",
                "Revoke Wi-Fi Access",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            ActionResult result = wifiManager.revokeAccess(
                    selectedRecord.accessId()
            );

            if (!result.success()) {
                showFormError(result.message(), btnRevoke);
                loadRecords(false, selectedRecord.accessId());
                return;
            }

            loadRecords(false, result.accessId());
            SwingStyles.showSuccess(lblStatus, result.message());
        } catch (SQLException exception) {
            showDatabaseError("Unable to revoke Wi-Fi access.", exception);
        }
    }

    private void loadSelectedRecord() {
        int viewRow = tblAccess.getSelectedRow();
        if (viewRow < 0 || viewRow >= currentRecords.size()) {
            selectedRecord = null;
            clearDetails();
            updateControlStates();
            return;
        }

        selectedRecord = currentRecords.get(viewRow);
        countdownExpiryRefreshRequestedForId = null;
        populateFormFromRecord(selectedRecord);
        populateDetails(selectedRecord);
        updateControlStates();

        SwingStyles.showStatus(
                lblStatus,
                "Selected Wi-Fi access: " + selectedRecord.displayId() + "."
        );
    }

    private void populateFormFromRecord(AccessRecord record) {
        updatingControls = true;
        try {
            txtAccessID.setText(record.displayId());
            selectClient(record.clientId());
            loadBookingOptions(record.clientId(), record.bookingId());
            txtValidityPeriod.setText(formatDuration(record.durationMinutes()));
            txtStartTime.setText(DATE_TIME_FORMAT.format(record.startTime()));
            txtExpiryTime.setText(DATE_TIME_FORMAT.format(record.expiryTime()));
            txtUsername.setText(record.wifiUsername());
            txtPassword.setText(record.wifiPassword());
            lblFormMessage.setText(" ");
        } finally {
            updatingControls = false;
        }
    }

    private void populateDetails(AccessRecord record) {
        lblDetailAccessID.setText(record.displayId());
        lblDetailClient.setText(
                record.clientName() + " (" + record.clientDisplayId() + ")"
        );
        lblDetailContact.setText(record.contactNumber());
        lblDetailCompany.setText(blankAsDash(record.company()));
        lblDetailBooking.setText(record.linkedBookingText());
        lblDetailUsername.setText(record.wifiUsername());
        lblDetailPassword.setText(record.wifiPassword());
        lblDetailStart.setText(DATE_TIME_FORMAT.format(record.startTime()));
        lblDetailExpiry.setText(DATE_TIME_FORMAT.format(record.expiryTime()));
        lblDetailDuration.setText(formatDuration(record.durationMinutes()));
        updateRemainingTime();
        styleDetailStatus(record.status());

        detailsCardLayout.show(pnlDetailsContent, DETAILS_VALUE_CARD);
        pnlDetailsContent.revalidate();
        pnlDetailsContent.repaint();
    }

    private void styleDetailStatus(String status) {
        lblDetailStatus.setText(status);
        lblDetailStatus.setOpaque(true);
        lblDetailStatus.setHorizontalAlignment(SwingConstants.CENTER);
        lblDetailStatus.setBorder(new EmptyBorder(2, 8, 2, 8));

        switch (status) {
            case "Active" -> {
                lblDetailStatus.setBackground(AppTheme.CONFIRMED_BG);
                lblDetailStatus.setForeground(AppTheme.SUCCESS);
            }
            case "Expired" -> {
                lblDetailStatus.setBackground(AppTheme.COMPLETED_BG);
                lblDetailStatus.setForeground(AppTheme.COMPLETED_FG);
            }
            case "Revoked" -> {
                lblDetailStatus.setBackground(AppTheme.CANCELLED_BG);
                lblDetailStatus.setForeground(AppTheme.CANCELLED_FG);
            }
            default -> {
                lblDetailStatus.setBackground(AppTheme.TABLE_HEADER);
                lblDetailStatus.setForeground(AppTheme.TEXT_MUTED);
            }
        }
    }

    private void copySelectedCredentials() {
        if (selectedRecord == null) {
            return;
        }

        String credentials = """
                Wi-Fi Access Credentials
                Client: %s
                Username: %s
                Password: %s
                Validity: %s
                Expires: %s
                """.formatted(
                selectedRecord.clientName(),
                selectedRecord.wifiUsername(),
                selectedRecord.wifiPassword(),
                formatDuration(selectedRecord.durationMinutes()),
                DATE_TIME_FORMAT.format(selectedRecord.expiryTime())
        ).strip();

        try {
            Toolkit.getDefaultToolkit()
                    .getSystemClipboard()
                    .setContents(new StringSelection(credentials), null);
            SwingStyles.showSuccess(
                    lblStatus,
                    "Wi-Fi credentials copied to clipboard."
            );
        } catch (IllegalStateException exception) {
            SwingStyles.showError(
                    lblStatus,
                    "Clipboard is currently unavailable. Please try again."
            );
        }
    }

    private void updateRemainingTime() {
        if (selectedRecord == null) {
            lblDetailRemaining.setText("-");
            lblDetailRemaining.setForeground(AppTheme.TEXT_MUTED);
            return;
        }

        if (!"Active".equalsIgnoreCase(selectedRecord.status())) {
            boolean expired = "Expired".equalsIgnoreCase(
                    selectedRecord.status()
            );
            lblDetailRemaining.setText(expired ? "Expired" : "-");
            lblDetailRemaining.setForeground(
                    expired ? AppTheme.ERROR : AppTheme.TEXT_MUTED
            );
            return;
        }

        Duration remaining = Duration.between(
                LocalDateTime.now(),
                selectedRecord.expiryTime()
        );

        long seconds = remaining.getSeconds();
        if (seconds <= 0) {
            lblDetailRemaining.setText("Expired");
            lblDetailRemaining.setForeground(AppTheme.ERROR);

            if (!Integer.valueOf(selectedRecord.accessId())
                    .equals(countdownExpiryRefreshRequestedForId)) {
                countdownExpiryRefreshRequestedForId =
                        selectedRecord.accessId();
                refreshExpiredSessions();
            }
            return;
        }

        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long remainderSeconds = seconds % 60;

        if (hours > 0) {
            lblDetailRemaining.setText(
                    String.format(
                            "%dh %02dm %02ds",
                            hours,
                            minutes,
                            remainderSeconds
                    )
            );
        } else {
            lblDetailRemaining.setText(
                    String.format("%dm %02ds", minutes, remainderSeconds)
            );
        }

        if (seconds <= 10 * 60) {
            lblDetailRemaining.setForeground(AppTheme.ERROR);
        } else if (seconds <= 30 * 60) {
            lblDetailRemaining.setForeground(new Color(0xF5, 0x82, 0x1F));
        } else {
            lblDetailRemaining.setForeground(AppTheme.SUCCESS);
        }
    }

    private void refreshTableView() {
        txtSearch.setText("");
        cboStatusFilter.setSelectedItem("All Statuses");
        cboSessionFilter.setSelectedItem("All Sessions");
        loadReferenceData(false);
        loadRecords(false, null);
        clearForm(false);
        SwingStyles.showStatus(lblStatus, "Wi-Fi access records refreshed.");
    }

    private void clearForm(boolean showMessage) {
        selectedRecord = null;
        tblAccess.clearSelection();
        tblAccess.getSelectionModel().setAnchorSelectionIndex(-1);
        tblAccess.getSelectionModel().setLeadSelectionIndex(-1);

        updatingControls = true;
        try {
            txtAccessID.setText("Auto-generated");
            cboClient.setSelectedIndex(cboClient.getItemCount() > 0 ? 0 : -1);
            loadBookingOptions(0, null);
            selectDefaultThreeHourDuration();
            clearGeneratedValues();
            lblFormMessage.setText(" ");
        } finally {
            updatingControls = false;
        }

        clearDetails();
        updateControlStates();

        if (showMessage) {
            SwingStyles.showStatus(
                    lblStatus,
                    "Ready. Select a client or Wi-Fi access record."
            );
        }
    }

    private void clearGeneratedValues() {
        txtAccessID.setText("Auto-generated");
        txtValidityPeriod.setText("3 Hours");
        txtStartTime.setText("Starts immediately");
        txtExpiryTime.setText("Calculated automatically");
        txtUsername.setText("Generated automatically");
        txtPassword.setText("Generated automatically");
        lblFormMessage.setText(" ");
    }

    private void clearDetails() {
        selectedRecord = null;
        countdownExpiryRefreshRequestedForId = null;
        lblDetailRemaining.setText("-");
        lblDetailRemaining.setForeground(AppTheme.TEXT_MUTED);
        detailsCardLayout.show(pnlDetailsContent, DETAILS_EMPTY_CARD);
        pnlDetailsContent.revalidate();
        pnlDetailsContent.repaint();
        updateControlStates();
    }

    private void updateControlStates() {
        boolean hasClient = selectedClientId() > 0;
        boolean hasDuration = true;
        boolean hasSelection = selectedRecord != null;
        boolean activeSelection = hasSelection
                && "Active".equalsIgnoreCase(selectedRecord.status())
                && selectedRecord.expiryTime().isAfter(LocalDateTime.now());

        btnGenerate.setEnabled(!hasSelection && hasClient && hasDuration);
        btnExtend.setEnabled(
                activeSelection
                && selectedRecord.remainingExtensionMinutes() >= 30
        );
        btnRevoke.setEnabled(activeSelection);
        btnCopyCredentials.setEnabled(hasSelection);
        btnSearch.setEnabled(true);
    }

    private ClientOption selectedClient() {
        Object selected = cboClient.getSelectedItem();
        return selected instanceof ClientOption option ? option : null;
    }

    private int selectedClientId() {
        ClientOption client = selectedClient();
        return client == null ? 0 : client.clientId();
    }

    private BookingOption selectedBooking() {
        Object selected = cboBooking.getSelectedItem();
        return selected instanceof BookingOption option ? option : null;
    }

    private void selectClient(int clientId) {
        cboClient.setSelectedIndex(0);
        for (int index = 0; index < cboClient.getItemCount(); index++) {
            ClientOption option = cboClient.getItemAt(index);
            if (option != null && option.clientId() == clientId) {
                cboClient.setSelectedIndex(index);
                return;
            }
        }
    }

    private void showFormError(String message, JComponent component) {
        lblFormMessage.setText(message);
        lblFormMessage.setForeground(AppTheme.ERROR);
        component.requestFocusInWindow();
    }

    private void showDatabaseError(String message, SQLException exception) {
        SwingStyles.showError(lblStatus, message);
        lblFormMessage.setText(message);
        lblFormMessage.setForeground(AppTheme.ERROR);

        JOptionPane.showMessageDialog(
                this,
                message + "\n\n" + exception.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private String currentUserDisplay() {
        if (mainFrame == null || mainFrame.getCurrentUserRole() == null) {
            return "Current Staff";
        }
        String role = mainFrame.getCurrentUserRole();
        return "ADMIN".equalsIgnoreCase(role)
                ? "Administrator"
                : "Staff";
    }

    /**
     * Prepares this panel to load a specific confirmed booking when navigation
     * finishes. MainJframe calls this before showing the Wi-Fi card.
     *
     * @param bookingId numeric database ID from the bookings table
     */
    public void loadForBooking(int bookingId) {
        pendingBookingId = bookingId > 0 ? bookingId : null;
    }

    private void preloadBooking(int bookingId) {
        try {
            BookingOption booking =
                    wifiManager.findEligibleConfirmedBooking(bookingId);

            if (booking == null) {
                clearForm(false);
                String message =
                        "The selected booking is missing, not confirmed, "
                        + "expired, or linked to an inactive client.";
                lblFormMessage.setText(message);
                lblFormMessage.setForeground(AppTheme.ERROR);
                SwingStyles.showError(lblStatus, message);
                return;
            }

            updatingControls = true;
            try {
                selectClient(booking.clientId());
                loadBookingOptions(
                        booking.clientId(),
                        booking.bookingId()
                );
                selectDefaultThreeHourDuration();
                clearGeneratedValues();
            } finally {
                updatingControls = false;
            }

            lblFormMessage.setText(
                    "The fixed 3-hour validity period was applied automatically."
            );
            lblFormMessage.setForeground(AppTheme.TEXT_MUTED);
            updateControlStates();

            SwingStyles.showStatus(
                    lblStatus,
                    "Confirmed booking loaded: "
                    + booking.displayId() + "."
            );
        } catch (SQLException exception) {
            showDatabaseError(
                    "Unable to load the selected confirmed booking.",
                    exception
            );
        }
    }

    private void selectDefaultThreeHourDuration() {
        txtValidityPeriod.setText("3 Hours");
    }

    /**
     * Keeps elapsed credentials from remaining visibly Active while this panel
     * stays open. The database remains the source of truth.
     */
    private void refreshExpiredSessions() {
        if (!isShowing() || loadingRecords) {
            return;
        }

        try {
            int changed = wifiManager.expireElapsedSessions();
            if (changed > 0) {
                Integer selectedId = selectedRecord == null
                        ? null
                        : selectedRecord.accessId();
                loadRecords(false, selectedId);
                SwingStyles.showStatus(
                        lblStatus,
                        changed + " elapsed Wi-Fi session(s) marked Expired."
                );
            }
        } catch (SQLException exception) {
            // Avoid repeated popups from the timer. Manual Refresh still shows
            // the normal database error dialog when staff needs diagnostics.
            expiryRefreshTimer.stop();
            SwingStyles.showError(
                    lblStatus,
                    "Automatic Wi-Fi expiry check paused: database unavailable."
            );
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (expiryRefreshTimer != null && !expiryRefreshTimer.isRunning()) {
            expiryRefreshTimer.start();
        }
        if (countdownTimer != null && !countdownTimer.isRunning()) {
            countdownTimer.start();
        }
    }

    @Override
    public void removeNotify() {
        if (expiryRefreshTimer != null) {
            expiryRefreshTimer.stop();
        }
        if (countdownTimer != null) {
            countdownTimer.stop();
        }
        super.removeNotify();
    }

    public void refreshData() {
        Integer bookingIdToLoad = pendingBookingId;
        pendingBookingId = null;

        loadReferenceData(false);
        loadRecords(false, null);
        clearForm(false);

        if (bookingIdToLoad != null) {
            preloadBooking(bookingIdToLoad);
        }
    }

    private static String blankAsDash(String value) {
        return value == null || value.trim().isBlank() ? "-" : value.trim();
    }

    private static String formatDuration(int minutes) {
        if (minutes < 60) {
            return minutes + " Minutes";
        }
        int hours = minutes / 60;
        int remainingMinutes = minutes % 60;
        String hourText = hours + (hours == 1 ? " Hour" : " Hours");
        return remainingMinutes == 0
                ? hourText
                : hourText + " " + remainingMinutes + " Minutes";
    }

    private record ExtensionOption(String label, int minutes) {
        @Override
        public String toString() {
            return label;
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
                    badge.setBackground(AppTheme.CONFIRMED_BG);
                    badge.setForeground(AppTheme.SUCCESS);
                }
                case "Expired" -> {
                    badge.setBackground(AppTheme.COMPLETED_BG);
                    badge.setForeground(AppTheme.COMPLETED_FG);
                }
                case "Revoked" -> {
                    badge.setBackground(AppTheme.CANCELLED_BG);
                    badge.setForeground(AppTheme.CANCELLED_FG);
                }
                default -> {
                    badge.setBackground(AppTheme.TABLE_HEADER);
                    badge.setForeground(AppTheme.TEXT_MUTED);
                }
            }
            return this;
        }
    }
    /**
     * Lays out the records and details cards using a fixed height ratio. This
     * prevents the empty or populated details card from changing the records
     * table height after a row is selected.
     */
    private static final class FixedRatioRowsLayout implements LayoutManager {

        private final double topRatio;
        private final int gap;

        private FixedRatioRowsLayout(double topRatio, int gap) {
            this.topRatio = Math.max(0.35, Math.min(0.60, topRatio));
            this.gap = Math.max(0, gap);
        }

        @Override
        public void addLayoutComponent(String name, Component component) {
        }

        @Override
        public void removeLayoutComponent(Component component) {
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {
            Insets insets = parent.getInsets();
            if (parent.getComponentCount() < 2) {
                return new Dimension(
                        insets.left + insets.right,
                        insets.top + insets.bottom
                );
            }

            Dimension top = parent.getComponent(0).getPreferredSize();
            Dimension bottom = parent.getComponent(1).getPreferredSize();
            return new Dimension(
                    insets.left + Math.max(top.width, bottom.width)
                    + insets.right,
                    insets.top + top.height + gap + bottom.height
                    + insets.bottom
            );
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            Insets insets = parent.getInsets();
            if (parent.getComponentCount() < 2) {
                return new Dimension(
                        insets.left + insets.right,
                        insets.top + insets.bottom
                );
            }

            Dimension top = parent.getComponent(0).getMinimumSize();
            Dimension bottom = parent.getComponent(1).getMinimumSize();
            return new Dimension(
                    insets.left + Math.max(top.width, bottom.width)
                    + insets.right,
                    insets.top + top.height + gap + bottom.height
                    + insets.bottom
            );
        }

        @Override
        public void layoutContainer(Container parent) {
            if (parent.getComponentCount() < 2) {
                return;
            }

            Insets insets = parent.getInsets();
            int availableWidth = Math.max(
                    0,
                    parent.getWidth() - insets.left - insets.right
            );
            int availableHeight = Math.max(
                    0,
                    parent.getHeight() - insets.top - insets.bottom - gap
            );

            int topHeight = (int) Math.round(availableHeight * topRatio);
            int bottomHeight = availableHeight - topHeight;

            parent.getComponent(0).setBounds(
                    insets.left,
                    insets.top,
                    availableWidth,
                    topHeight
            );
            parent.getComponent(1).setBounds(
                    insets.left,
                    insets.top + topHeight + gap,
                    availableWidth,
                    bottomHeight
            );
        }
    }

    /**
     * Lays out the form and records columns using a fixed width ratio, so the
     * panel does not jump horizontally when the details card changes content.
     */
    private static final class FixedRatioColumnsLayout implements LayoutManager {

        private final double leftRatio;
        private final int gap;

        private FixedRatioColumnsLayout(double leftRatio, int gap) {
            this.leftRatio = Math.max(0.20, Math.min(0.50, leftRatio));
            this.gap = Math.max(0, gap);
        }

        @Override
        public void addLayoutComponent(String name, Component component) {
        }

        @Override
        public void removeLayoutComponent(Component component) {
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {
            Insets insets = parent.getInsets();
            if (parent.getComponentCount() < 2) {
                return new Dimension(
                        insets.left + insets.right,
                        insets.top + insets.bottom
                );
            }

            Dimension left = parent.getComponent(0).getPreferredSize();
            Dimension right = parent.getComponent(1).getPreferredSize();
            return new Dimension(
                    insets.left + left.width + gap + right.width + insets.right,
                    insets.top + Math.max(left.height, right.height) + insets.bottom
            );
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            Insets insets = parent.getInsets();
            if (parent.getComponentCount() < 2) {
                return new Dimension(
                        insets.left + insets.right,
                        insets.top + insets.bottom
                );
            }

            Dimension left = parent.getComponent(0).getMinimumSize();
            Dimension right = parent.getComponent(1).getMinimumSize();
            return new Dimension(
                    insets.left + left.width + gap + right.width + insets.right,
                    insets.top + Math.max(left.height, right.height) + insets.bottom
            );
        }

        @Override
        public void layoutContainer(Container parent) {
            if (parent.getComponentCount() < 2) {
                return;
            }

            Insets insets = parent.getInsets();
            int availableWidth = Math.max(
                    0,
                    parent.getWidth() - insets.left - insets.right - gap
            );
            int availableHeight = Math.max(
                    0,
                    parent.getHeight() - insets.top - insets.bottom
            );

            int leftWidth = (int) Math.round(availableWidth * leftRatio);
            int rightWidth = availableWidth - leftWidth;

            parent.getComponent(0).setBounds(
                    insets.left,
                    insets.top,
                    leftWidth,
                    availableHeight
            );
            parent.getComponent(1).setBounds(
                    insets.left + leftWidth + gap,
                    insets.top,
                    rightWidth,
                    availableHeight
            );
        }
    }

}
