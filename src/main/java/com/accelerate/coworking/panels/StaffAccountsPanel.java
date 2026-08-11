package com.accelerate.coworking.panels;

import com.accelerate.coworking.MainJframe;
import com.accelerate.coworking.manager.StaffAccountManager;
import com.accelerate.coworking.manager.StaffAccountManager.StaffAccount;
import com.accelerate.coworking.ui.AppTheme;
import com.accelerate.coworking.ui.SwingStyles;
import java.awt.BorderLayout;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;

/** Administrator-only staff account creation and maintenance panel. */
public final class StaffAccountsPanel extends JPanel {

    private static final String ALL_ROLES = "All Roles";
    private static final String ALL_STATUSES = "All Statuses";

    private static final String LABEL_ADMIN = "Administrator";
    private static final String LABEL_FRONT_DESK = "Front Desk Staff";
    private static final String LABEL_BOOKING = "Booking Staff";
    private static final String LABEL_PERSONNEL = "Authorized Personnel";

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy hh:mm a", Locale.ENGLISH);

    private final MainJframe mainFrame;
    private final StaffAccountManager accountManager = new StaffAccountManager();

    private final JTextField txtFullName = new JTextField();
    private final JTextField txtUsername = new JTextField();
    private final JComboBox<String> cboRole = new JComboBox<>(new String[]{
        LABEL_ADMIN,
        LABEL_FRONT_DESK,
        LABEL_BOOKING,
        LABEL_PERSONNEL
    });
    private final JPasswordField txtPassword = new JPasswordField();
    private final JPasswordField txtConfirmPassword = new JPasswordField();

    private final JButton btnSave = new JButton("Create Account");
    private final JButton btnUpdate = new JButton("Update Account");
    private final JButton btnClear = new JButton("Clear");

    private final JTextField txtSearch = new JTextField();
    private final JComboBox<String> cboRoleFilter = new JComboBox<>(new String[]{
        ALL_ROLES,
        LABEL_ADMIN,
        LABEL_FRONT_DESK,
        LABEL_BOOKING,
        LABEL_PERSONNEL
    });
    private final JComboBox<String> cboStatusFilter = new JComboBox<>(new String[]{
        ALL_STATUSES,
        StaffAccountManager.STATUS_ACTIVE,
        StaffAccountManager.STATUS_INACTIVE
    });
    private final JButton btnSearch = new JButton("Search");
    private final JButton btnRefresh = new JButton("Refresh");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{
                "Staff ID",
                "Full Name",
                "Username",
                "Role",
                "Status",
                "Last Login"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblAccounts = new JTable(tableModel);
    private final JScrollPane scrAccounts = new JScrollPane(tblAccounts);
    private final JLabel lblTotal = new JLabel("Total: 0");

    private final JButton btnToggleStatus = new JButton("Deactivate");
    private final JButton btnResetPassword = new JButton("Reset Password");
    private final JLabel lblStatus = new JLabel(
            "Ready. Create a staff account or select an existing account."
    );

    private int selectedStaffId = -1;
    private String selectedStatus = "";
    private String selectedRoleCode = "";

    public StaffAccountsPanel(MainJframe mainFrame) {
        this.mainFrame = mainFrame;
        buildPanel();
        configureEvents();
        clearForm(false);
    }

    private void buildPanel() {
        setLayout(new BorderLayout(0, AppTheme.SECTION_GAP));
        setBackground(AppTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                AppTheme.OUTER_MARGIN,
                AppTheme.OUTER_MARGIN,
                AppTheme.OUTER_MARGIN,
                AppTheme.OUTER_MARGIN
        ));

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER),
                BorderFactory.createEmptyBorder(0, 0, 12, 0)
        ));

        JLabel title = new JLabel("Staff Account Management");
        title.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 20));
        title.setForeground(AppTheme.PRIMARY_DARK);

        JLabel subtitle = new JLabel(
                "Create accounts, assign roles, reset passwords, and control staff access."
        );
        subtitle.setFont(AppTheme.SUBTITLE_FONT);
        subtitle.setForeground(AppTheme.TEXT_MUTED);

        panel.add(title);
        panel.add(Box.createVerticalStrut(4));
        panel.add(subtitle);
        return panel;
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.34;
        gbc.insets = new Insets(0, 0, 0, 8);
        content.add(createAccountForm(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.66;
        gbc.insets = new Insets(0, 8, 0, 0);
        content.add(createAccountList(), gbc);

        return content;
    }

    private JPanel createAccountForm() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(AppTheme.SURFACE);
        card.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        card.setMinimumSize(new Dimension(315, 0));

        JLabel header = createCardHeader("Staff Account Information");
        card.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppTheme.SURFACE);
        form.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        SwingStyles.styleInput(txtFullName);
        SwingStyles.styleInput(txtUsername);
        SwingStyles.styleInput(cboRole);
        SwingStyles.styleInput(txtPassword);
        SwingStyles.styleInput(txtConfirmPassword);

        txtFullName.putClientProperty("JTextField.placeholderText", "Enter full name");
        txtUsername.putClientProperty("JTextField.placeholderText", "Enter username");
        txtPassword.putClientProperty("JTextField.placeholderText", "Minimum 8 characters");
        txtConfirmPassword.putClientProperty("JTextField.placeholderText", "Repeat password");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;
        row = addFormField(form, gbc, row, "Full Name", txtFullName);
        row = addFormField(form, gbc, row, "Username", txtUsername);
        row = addFormField(form, gbc, row, "Role", cboRole);
        row = addFormField(form, gbc, row, "Password", txtPassword);
        row = addFormField(form, gbc, row, "Confirm Password", txtConfirmPassword);

        JLabel passwordNote = new JLabel(
                "Password fields are used only when creating a new account."
        );
        passwordNote.setFont(new Font(AppTheme.FONT_FAMILY, Font.ITALIC, 10));
        passwordNote.setForeground(AppTheme.TEXT_MUTED);
        gbc.gridy = row++;
        gbc.weighty = 0.0;
        gbc.insets = new Insets(0, 0, 10, 0);
        form.add(passwordNote, gbc);

        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 6));
        buttons.setOpaque(false);
        SwingStyles.stylePrimaryButton(btnSave);
        SwingStyles.styleAccentButton(btnUpdate);
        SwingStyles.styleSecondaryButton(btnClear);
        buttons.add(btnSave);
        buttons.add(btnUpdate);
        buttons.add(btnClear);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(buttons, gbc);

        gbc.gridy = row;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(Box.createVerticalGlue(), gbc);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        formScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        formScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );
        formScroll.getVerticalScrollBar().setUnitIncrement(12);
        formScroll.getViewport().setBackground(AppTheme.SURFACE);

        card.add(formScroll, BorderLayout.CENTER);
        return card;
    }

    private int addFormField(
            JPanel parent,
            GridBagConstraints gbc,
            int row,
            String labelText,
            Component component
    ) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 11));
        label.setForeground(AppTheme.PRIMARY_DARK);

        gbc.gridy = row++;
        gbc.weighty = 0.0;
        gbc.insets = new Insets(0, 0, 5, 0);
        parent.add(label, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 10, 0);
        parent.add(component, gbc);
        return row;
    }

    private JPanel createAccountList() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(AppTheme.SURFACE);
        card.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(AppTheme.SURFACE);
        north.add(createListHeader(), BorderLayout.NORTH);
        north.add(createFilters(), BorderLayout.SOUTH);
        card.add(north, BorderLayout.NORTH);

        configureTable();
        card.add(scrAccounts, BorderLayout.CENTER);
        card.add(createTableActions(), BorderLayout.SOUTH);
        return card;
    }

    private JPanel createListHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.TABLE_HEADER);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel title = new JLabel("Staff Accounts");
        title.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 12));
        title.setForeground(AppTheme.PRIMARY_DARK);
        lblTotal.setFont(AppTheme.BODY_FONT);
        lblTotal.setForeground(AppTheme.TEXT_MUTED);

        header.add(title, BorderLayout.WEST);
        header.add(lblTotal, BorderLayout.EAST);
        return header;
    }

    private JPanel createFilters() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(AppTheme.SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        SwingStyles.styleInput(txtSearch);
        SwingStyles.styleInput(cboRoleFilter);
        SwingStyles.styleInput(cboStatusFilter);
        txtSearch.putClientProperty(
                "JTextField.placeholderText",
                "Search name or username"
        );
        cboRoleFilter.setPrototypeDisplayValue("Authorized Personnel");
        cboStatusFilter.setPrototypeDisplayValue("All Statuses");
        cboRoleFilter.setPreferredSize(new Dimension(150, AppTheme.BUTTON_HEIGHT));
        cboRoleFilter.setMinimumSize(new Dimension(135, AppTheme.BUTTON_HEIGHT));
        cboStatusFilter.setPreferredSize(new Dimension(112, AppTheme.BUTTON_HEIGHT));
        cboStatusFilter.setMinimumSize(new Dimension(105, AppTheme.BUTTON_HEIGHT));

        SwingStyles.stylePrimaryButton(btnSearch);
        SwingStyles.styleSecondaryButton(btnRefresh);
        SwingStyles.setButtonWidth(btnSearch, 100);
        SwingStyles.setButtonWidth(btnRefresh, 100);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 8);

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        panel.add(txtSearch, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.0;
        panel.add(cboRoleFilter, gbc);

        gbc.gridx = 2;
        panel.add(cboStatusFilter, gbc);

        gbc.gridx = 3;
        panel.add(btnSearch, gbc);

        gbc.gridx = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(btnRefresh, gbc);
        return panel;
    }

    private void configureTable() {
        SwingStyles.styleTable(tblAccounts, scrAccounts);
        tblAccounts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblAccounts.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblAccounts.setRowHeight(38);
        tblAccounts.setFocusable(false);

        tblAccounts.setDefaultRenderer(Object.class, new AccountCellRenderer());
        tblAccounts.getColumnModel().getColumn(4)
                .setCellRenderer(new AccountStatusRenderer());

        TableColumnModel columns = tblAccounts.getColumnModel();
        int[] widths = {70, 155, 110, 135, 85, 135};
        for (int index = 0; index < widths.length; index++) {
            columns.getColumn(index).setPreferredWidth(widths[index]);
        }
        columns.getColumn(0).setMaxWidth(90);
        columns.getColumn(4).setMaxWidth(105);
    }

    private JPanel createTableActions() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        panel.setBackground(AppTheme.SURFACE);
        panel.setBorder(BorderFactory.createMatteBorder(
                1,
                0,
                0,
                0,
                AppTheme.BORDER
        ));

        SwingStyles.styleDangerButton(btnToggleStatus);
        SwingStyles.styleSecondaryButton(btnResetPassword);
        SwingStyles.setButtonWidth(btnToggleStatus, 130);
        SwingStyles.setButtonWidth(btnResetPassword, 140);

        panel.add(btnResetPassword);
        panel.add(btnToggleStatus);
        return panel;
    }

    private JLabel createCardHeader(String text) {
        JLabel label = new JLabel(text);
        label.setOpaque(true);
        label.setBackground(AppTheme.PRIMARY_DARK);
        label.setForeground(Color.WHITE);
        label.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 13));
        label.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        return label;
    }

    private JPanel createStatusBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        lblStatus.setFont(new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 11));
        lblStatus.setForeground(AppTheme.TEXT_MUTED);
        panel.add(lblStatus, BorderLayout.WEST);
        return panel;
    }

    private void configureEvents() {
        DocumentListener listener = new DocumentListener() {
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
        txtFullName.getDocument().addDocumentListener(listener);
        txtUsername.getDocument().addDocumentListener(listener);
        txtPassword.getDocument().addDocumentListener(listener);
        txtConfirmPassword.getDocument().addDocumentListener(listener);

        btnSave.addActionListener(event -> createAccount());
        btnUpdate.addActionListener(event -> updateAccount());
        btnClear.addActionListener(event -> clearForm(true));
        btnSearch.addActionListener(event -> loadAccounts(false));
        btnRefresh.addActionListener(event -> {
            txtSearch.setText("");
            cboRoleFilter.setSelectedIndex(0);
            cboStatusFilter.setSelectedIndex(0);
            loadAccounts(true);
        });
        txtSearch.addActionListener(event -> loadAccounts(false));
        btnToggleStatus.addActionListener(event -> toggleSelectedStatus());
        btnResetPassword.addActionListener(event -> resetSelectedPassword());

        tblAccounts.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                loadSelectedAccount();
            }
        });
    }

    private void createAccount() {
        char[] password = txtPassword.getPassword();
        char[] confirmation = txtConfirmPassword.getPassword();
        try {
            if (!Arrays.equals(password, confirmation)) {
                throw new IllegalArgumentException("Passwords do not match.");
            }

            accountManager.createAccount(
                    txtFullName.getText(),
                    txtUsername.getText(),
                    password,
                    roleCodeFromLabel(String.valueOf(cboRole.getSelectedItem()))
            );
            clearForm(false);
            loadAccounts(false);
            showSuccess("Staff account created successfully.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        } catch (SQLException exception) {
            exception.printStackTrace();
            showError("Unable to create the staff account. Check the database connection.");
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
        }
    }

    private void updateAccount() {
        if (selectedStaffId <= 0) {
            showError("Select a staff account to update.");
            return;
        }

        String newRole = roleCodeFromLabel(String.valueOf(cboRole.getSelectedItem()));
        if (mainFrame != null
                && selectedStaffId == mainFrame.getCurrentUserId()
                && !newRole.equals(selectedRoleCode)) {
            showError("You cannot change the role of the account currently signed in.");
            return;
        }

        try {
            accountManager.updateAccount(
                    selectedStaffId,
                    txtFullName.getText(),
                    txtUsername.getText(),
                    newRole
            );
            int keepSelectedId = selectedStaffId;
            loadAccounts(false);
            selectAccountById(keepSelectedId);
            showSuccess("Staff account updated successfully.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        } catch (SQLException exception) {
            exception.printStackTrace();
            showError("Unable to update the staff account. Check the database connection.");
        }
    }

    private void toggleSelectedStatus() {
        if (selectedStaffId <= 0) {
            showError("Select a staff account first.");
            return;
        }

        boolean deactivating = StaffAccountManager.STATUS_ACTIVE
                .equalsIgnoreCase(selectedStatus);
        if (deactivating
                && mainFrame != null
                && selectedStaffId == mainFrame.getCurrentUserId()) {
            showError("You cannot deactivate the account currently signed in.");
            return;
        }

        String newStatus = deactivating
                ? StaffAccountManager.STATUS_INACTIVE
                : StaffAccountManager.STATUS_ACTIVE;
        String action = deactivating ? "deactivate" : "activate";

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to " + action + " this staff account?",
                "Confirm Account Status",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            accountManager.setStatus(selectedStaffId, newStatus);
            int keepSelectedId = selectedStaffId;
            loadAccounts(false);
            selectAccountById(keepSelectedId);
            showSuccess("Staff account " + newStatus.toLowerCase(Locale.ENGLISH) + ".");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        } catch (SQLException exception) {
            exception.printStackTrace();
            showError("Unable to change the account status. Check the database connection.");
        }
    }

    private void resetSelectedPassword() {
        if (selectedStaffId <= 0) {
            showError("Select a staff account first.");
            return;
        }

        JPasswordField newPassword = new JPasswordField(22);
        JPasswordField confirmPassword = new JPasswordField(22);
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.add(new JLabel("New Password"));
        form.add(newPassword);
        form.add(new JLabel("Confirm Password"));
        form.add(confirmPassword);
        form.add(new JLabel("Minimum 8 characters."));

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Reset Staff Password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        char[] password = newPassword.getPassword();
        char[] confirmation = confirmPassword.getPassword();
        try {
            if (!Arrays.equals(password, confirmation)) {
                throw new IllegalArgumentException("Passwords do not match.");
            }
            accountManager.resetPassword(selectedStaffId, password);
            showSuccess("Password reset successfully.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        } catch (SQLException exception) {
            exception.printStackTrace();
            showError("Unable to reset the password. Check the database connection.");
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
        }
    }

    private void loadAccounts(boolean clearSelection) {
        try {
            int selectedBefore = clearSelection ? -1 : selectedStaffId;
            List<StaffAccount> accounts = accountManager.findAccounts(
                    txtSearch.getText(),
                    filterRoleCode(),
                    filterStatusCode()
            );

            tableModel.setRowCount(0);
            for (StaffAccount account : accounts) {
                tableModel.addRow(new Object[]{
                    account.staffId(),
                    account.fullName(),
                    account.username(),
                    roleLabelFromCode(account.role()),
                    account.status(),
                    formatDateTime(account.lastLoginAt())
                });
            }
            lblTotal.setText("Total: " + accounts.size());

            if (selectedBefore > 0) {
                selectAccountById(selectedBefore);
            } else {
                clearForm(false);
            }
            showStatus("Staff accounts loaded successfully.");
        } catch (SQLException exception) {
            exception.printStackTrace();
            tableModel.setRowCount(0);
            lblTotal.setText("Total: 0");
            clearForm(false);
            showError("Unable to load staff accounts. Check the database connection.");
        }
    }

    private void loadSelectedAccount() {
        int viewRow = tblAccounts.getSelectedRow();
        if (viewRow < 0) {
            selectedStaffId = -1;
            selectedStatus = "";
            selectedRoleCode = "";
            updateControlStates();
            return;
        }

        int row = tblAccounts.convertRowIndexToModel(viewRow);
        selectedStaffId = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
        txtFullName.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        txtUsername.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        String selectedRoleLabel = String.valueOf(tableModel.getValueAt(row, 3));
        cboRole.setSelectedItem(selectedRoleLabel);
        selectedRoleCode = roleCodeFromLabel(selectedRoleLabel);
        selectedStatus = String.valueOf(tableModel.getValueAt(row, 4));
        txtPassword.setText("");
        txtConfirmPassword.setText("");
        updateControlStates();
        showStatus("Selected staff account ST-" + String.format("%04d", selectedStaffId) + ".");
    }

    private void selectAccountById(int staffId) {
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0))) == staffId) {
                tblAccounts.setRowSelectionInterval(row, row);
                tblAccounts.scrollRectToVisible(tblAccounts.getCellRect(row, 0, true));
                return;
            }
        }
        clearForm(false);
    }

    private void clearForm(boolean clearTableSelection) {
        selectedStaffId = -1;
        selectedStatus = "";
        selectedRoleCode = "";
        txtFullName.setText("");
        txtUsername.setText("");
        cboRole.setSelectedItem(LABEL_FRONT_DESK);
        txtPassword.setText("");
        txtConfirmPassword.setText("");
        if (clearTableSelection) {
            tblAccounts.clearSelection();
        }
        updateControlStates();
    }

    private void updateControlStates() {
        boolean hasSelection = selectedStaffId > 0;
        boolean hasBasicFields = !txtFullName.getText().trim().isBlank()
                && !txtUsername.getText().trim().isBlank();
        boolean hasCreatePasswords = txtPassword.getPassword().length >= 8
                && txtConfirmPassword.getPassword().length >= 8;

        txtPassword.setEnabled(!hasSelection);
        txtConfirmPassword.setEnabled(!hasSelection);
        btnSave.setEnabled(!hasSelection && hasBasicFields && hasCreatePasswords);
        btnUpdate.setEnabled(hasSelection && hasBasicFields);
        btnResetPassword.setEnabled(hasSelection);
        btnToggleStatus.setEnabled(hasSelection);
        btnToggleStatus.setText(
                StaffAccountManager.STATUS_INACTIVE.equalsIgnoreCase(selectedStatus)
                        ? "Activate"
                        : "Deactivate"
        );
    }

    private String filterRoleCode() {
        String label = String.valueOf(cboRoleFilter.getSelectedItem());
        return ALL_ROLES.equals(label) ? "ALL" : roleCodeFromLabel(label);
    }

    private String filterStatusCode() {
        String status = String.valueOf(cboStatusFilter.getSelectedItem());
        return ALL_STATUSES.equals(status) ? "ALL" : status;
    }

    private String roleCodeFromLabel(String label) {
        return switch (label) {
            case LABEL_ADMIN -> StaffAccountManager.ROLE_ADMIN;
            case LABEL_FRONT_DESK -> StaffAccountManager.ROLE_FRONT_DESK;
            case LABEL_BOOKING -> StaffAccountManager.ROLE_BOOKING_STAFF;
            case LABEL_PERSONNEL -> StaffAccountManager.ROLE_AUTHORIZED_PERSONNEL;
            default -> throw new IllegalArgumentException("Invalid staff role.");
        };
    }

    private String roleLabelFromCode(String role) {
        if (role == null) {
            return "";
        }
        return switch (role.toUpperCase(Locale.ENGLISH)) {
            case StaffAccountManager.ROLE_ADMIN -> LABEL_ADMIN;
            case StaffAccountManager.ROLE_FRONT_DESK -> LABEL_FRONT_DESK;
            case StaffAccountManager.ROLE_BOOKING_STAFF -> LABEL_BOOKING;
            case StaffAccountManager.ROLE_AUTHORIZED_PERSONNEL -> LABEL_PERSONNEL;
            default -> role;
        };
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? "Never" : value.format(DATE_TIME_FORMAT);
    }

    private void showStatus(String message) {
        lblStatus.setForeground(AppTheme.TEXT_MUTED);
        lblStatus.setText(message);
    }

    private void showSuccess(String message) {
        lblStatus.setForeground(AppTheme.SUCCESS);
        lblStatus.setText(message);
    }

    private void showError(String message) {
        lblStatus.setForeground(AppTheme.ERROR);
        lblStatus.setText(message == null || message.isBlank() ? "Something went wrong." : message);
    }

    /** Reloaded whenever MainJframe displays this card. */
    public void refreshData() {
        loadAccounts(true);
    }

    private static class AccountCellRenderer extends DefaultTableCellRenderer {

        private AccountCellRenderer() {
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
            setBackground(isSelected
                    ? table.getSelectionBackground()
                    : AppTheme.SURFACE);
            setHorizontalAlignment(column == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
            return this;
        }
    }

    private static final class AccountStatusRenderer implements TableCellRenderer {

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
            wrapper.setBackground(isSelected
                    ? table.getSelectionBackground()
                    : AppTheme.SURFACE);

            JLabel badge = new JLabel(status, SwingConstants.CENTER);
            badge.setOpaque(true);
            badge.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 10));
            badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
            if (StaffAccountManager.STATUS_ACTIVE.equalsIgnoreCase(status)) {
                badge.setBackground(AppTheme.CONFIRMED_BG);
                badge.setForeground(AppTheme.SUCCESS);
            } else {
                badge.setBackground(AppTheme.CANCELLED_BG);
                badge.setForeground(AppTheme.ERROR);
            }
            wrapper.add(badge);
            return wrapper;
        }
    }
}
