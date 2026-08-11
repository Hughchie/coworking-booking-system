package com.accelerate.coworking.panels;

import com.accelerate.coworking.MainJframe;
import com.accelerate.coworking.manager.AuthManager;
import com.accelerate.coworking.ui.AppTheme;
import com.accelerate.coworking.ui.SwingStyles;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Container;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.HierarchyEvent;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Login screen recreated from the approved Stitch LoginPanel design.
 *
 * This panel is hand-coded so the proportions remain predictable when the
 * MainJframe is resized. Authentication is performed against the MySQL
 * staff_accounts table using BCrypt password verification.
 */
public class LoginPanel extends JPanel {


    private static final Color RIGHT_BACKGROUND = AppTheme.BACKGROUND;
    private static final Color DISABLED_BUTTON = new Color(0xB0, 0xB0, 0xB5);

    private final MainJframe mainFrame;
    private final AuthManager authManager = new AuthManager();

    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JCheckBox chkShowPassword = new JCheckBox("Show password");
    private final JLabel lblLoginError = new JLabel(" ");
    private final JButton btnLogin = new JButton("SIGN IN");

    private char passwordEchoChar;

    public LoginPanel(MainJframe mainFrame) {
        this.mainFrame = mainFrame;
        initializeUi();
        configureBehavior();
    }

    private void initializeUi() {
        setLayout(new TwoColumnLayout(0.45));
        setBackground(RIGHT_BACKGROUND);
        setMinimumSize(new Dimension(900, 600));

        add(createBrandingPanel());
        add(createLoginArea());
    }

    private JPanel createBrandingPanel() {
        BrandingPanel panel = new BrandingPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(AppTheme.PRIMARY_DARK);
        panel.setMinimumSize(new Dimension(410, 600));
        panel.setPreferredSize(new Dimension(540, 800));
        panel.setBorder(BorderFactory.createEmptyBorder(52, 54, 28, 48));

        JPanel brandContent = new JPanel();
        brandContent.setOpaque(false);
        brandContent.setLayout(new BoxLayout(brandContent, BoxLayout.Y_AXIS));
        brandContent.setPreferredSize(new Dimension(460, 250));
        brandContent.setMinimumSize(new Dimension(360, 250));

        JPanel companyRow = new JPanel();
        companyRow.setOpaque(false);
        companyRow.setLayout(new BoxLayout(companyRow, BoxLayout.X_AXIS));
        companyRow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblAis = new JLabel("AIS", SwingConstants.CENTER);
        lblAis.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 12));
        lblAis.setForeground(Color.WHITE);
        lblAis.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        lblAis.setMinimumSize(new Dimension(36, 26));
        lblAis.setPreferredSize(new Dimension(36, 26));
        lblAis.setMaximumSize(new Dimension(36, 26));

        JLabel lblCompanyName = new JLabel("Accelerate Integrated Solutions");
        lblCompanyName.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 16));
        lblCompanyName.setForeground(Color.WHITE);

        companyRow.add(lblAis);
        companyRow.add(Box.createHorizontalStrut(12));
        companyRow.add(lblCompanyName);

        JPanel accentLine = new JPanel();
        accentLine.setBackground(AppTheme.ACCENT);
        accentLine.setAlignmentX(LEFT_ALIGNMENT);
        accentLine.setMinimumSize(new Dimension(42, 4));
        accentLine.setPreferredSize(new Dimension(42, 4));
        accentLine.setMaximumSize(new Dimension(42, 4));

        JTextArea txtSystemName = createTransparentTextArea(
                "Co-Working Space Booking and Wi-Fi Access Management System",
                new Font(AppTheme.FONT_FAMILY, Font.BOLD, 24),
                Color.WHITE
        );
        txtSystemName.setAlignmentX(LEFT_ALIGNMENT);
        txtSystemName.setMinimumSize(new Dimension(360, 76));
        txtSystemName.setPreferredSize(new Dimension(430, 76));
        txtSystemName.setMaximumSize(new Dimension(430, 76));

        JTextArea txtDescription = createTransparentTextArea(
                "Streamlined administrative controls for workspace scheduling, "
                + "client management, and network access provisioning.",
                new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 14),
                new Color(255, 255, 255, 205)
        );
        txtDescription.setAlignmentX(LEFT_ALIGNMENT);
        txtDescription.setMinimumSize(new Dimension(350, 70));
        txtDescription.setPreferredSize(new Dimension(420, 70));
        txtDescription.setMaximumSize(new Dimension(420, 70));

        brandContent.add(companyRow);
        brandContent.add(Box.createVerticalStrut(28));
        brandContent.add(accentLine);
        brandContent.add(Box.createVerticalStrut(26));
        brandContent.add(txtSystemName);
        brandContent.add(Box.createVerticalStrut(14));
        brandContent.add(txtDescription);

        JLabel lblCopyright = new JLabel(
                "© 2026 Accelerate Integrated Solutions. All rights reserved."
        );
        lblCopyright.setFont(new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 11));
        lblCopyright.setForeground(new Color(255, 255, 255, 145));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.weightx = 1.0;

        gbc.gridy = 0;
        gbc.weighty = 1.0;
        panel.add(brandContent, gbc);

        gbc.gridy = 1;
        gbc.weighty = 0.0;
        gbc.anchor = GridBagConstraints.SOUTHWEST;
        panel.add(lblCopyright, gbc);

        return panel;
    }

    private JPanel createLoginArea() {
        JPanel area = new JPanel(new GridBagLayout());
        area.setBackground(RIGHT_BACKGROUND);
        area.setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        JPanel card = createLoginCard();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        area.add(card, gbc);

        return area;
    }

    private JPanel createLoginCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(AppTheme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(34, 40, 30, 40)
        ));
        card.setPreferredSize(new Dimension(500, 410));
        card.setMinimumSize(new Dimension(430, 390));
        card.putClientProperty(
                "FlatLaf.style",
                "arc: 4; background: #FFFFFF"
        );

        JLabel lblLoginTitle = new JLabel("Welcome Back");
        lblLoginTitle.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 22));
        lblLoginTitle.setForeground(AppTheme.PRIMARY_DARK);

        JLabel lblLoginSubtitle = new JLabel(
                "Sign in using your authorized staff account"
        );
        lblLoginSubtitle.setFont(new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 12));
        lblLoginSubtitle.setForeground(AppTheme.TEXT_MUTED);

        JLabel lblUsername = createFieldLabel("Username");
        JLabel lblPassword = createFieldLabel("Password");

        SwingStyles.styleInput(txtUsername);
        SwingStyles.styleInput(txtPassword);
        txtUsername.setPreferredSize(new Dimension(410, 38));
        txtPassword.setPreferredSize(new Dimension(410, 38));
        txtUsername.putClientProperty(
                "JTextField.placeholderText",
                "Enter username"
        );
        txtPassword.putClientProperty(
                "JTextField.placeholderText",
                "Enter password"
        );
        txtUsername.putClientProperty(
                "FlatLaf.style",
                "arc: 3; borderColor: #C4C6D0; focusedBorderColor: #002452"
        );
        txtPassword.putClientProperty(
                "FlatLaf.style",
                "arc: 3; borderColor: #C4C6D0; focusedBorderColor: #002452"
        );

        chkShowPassword.setFont(new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 12));
        chkShowPassword.setForeground(AppTheme.TEXT_MUTED);
        chkShowPassword.setOpaque(false);
        chkShowPassword.setFocusPainted(false);
        chkShowPassword.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        lblLoginError.setFont(new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 12));
        lblLoginError.setForeground(AppTheme.ERROR);
        lblLoginError.setPreferredSize(new Dimension(410, 20));
        lblLoginError.setMinimumSize(new Dimension(300, 20));

        SwingStyles.stylePrimaryButton(btnLogin);
        btnLogin.setPreferredSize(new Dimension(410, 38));
        btnLogin.setMinimumSize(new Dimension(300, 38));
        btnLogin.putClientProperty(
                "FlatLaf.style",
                "arc: 3; background: #002452; foreground: #FFFFFF; "
                + "disabledBackground: #B0B0B5; disabledForeground: #FFFFFF; "
                + "focusedBorderColor: #002452"
        );
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lblSecurityNote = new JLabel(
                "Access is restricted to authorized staff.",
                SwingConstants.CENTER
        );
        lblSecurityNote.setFont(new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 11));
        lblSecurityNote.setForeground(AppTheme.TEXT_MUTED);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(lblLoginTitle, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(4, 0, 24, 0);
        card.add(lblLoginSubtitle, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(lblUsername, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(txtUsername, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(lblPassword, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(txtPassword, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(chkShowPassword, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(lblLoginError, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(btnLogin, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(lblSecurityNote, gbc);

        return card;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 12));
        label.setForeground(AppTheme.TEXT);
        return label;
    }

    private JTextArea createTransparentTextArea(
            String text,
            Font font,
            Color foreground
    ) {
        JTextArea area = new JTextArea(text);
        area.setFont(font);
        area.setForeground(foreground);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(null);
        return area;
    }

    private void configureBehavior() {
        passwordEchoChar = txtPassword.getEchoChar();

        DocumentListener credentialListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                credentialsChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                credentialsChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                credentialsChanged();
            }
        };

        txtUsername.getDocument().addDocumentListener(credentialListener);
        txtPassword.getDocument().addDocumentListener(credentialListener);

        txtUsername.addActionListener(event -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(this::attemptLogin);
        chkShowPassword.addActionListener(event -> togglePasswordVisibility());
        btnLogin.addActionListener(this::attemptLogin);

        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0
                    && isShowing()) {
                SwingUtilities.invokeLater(() -> {
                    if (getRootPane() != null) {
                        getRootPane().setDefaultButton(btnLogin);
                    }
                    txtUsername.requestFocusInWindow();
                });
            }
        });

        updateLoginButtonState();
    }

    private void credentialsChanged() {
        clearError();
        updateLoginButtonState();
    }

    private void updateLoginButtonState() {
        boolean hasUsername = !txtUsername.getText().trim().isEmpty();
        boolean hasPassword = txtPassword.getPassword().length > 0;
        btnLogin.setEnabled(hasUsername && hasPassword);
        btnLogin.setBackground(
                btnLogin.isEnabled() ? AppTheme.PRIMARY_DARK : DISABLED_BUTTON
        );
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setCursor(Cursor.getPredefinedCursor(
                btnLogin.isEnabled()
                        ? Cursor.HAND_CURSOR
                        : Cursor.DEFAULT_CURSOR
        ));
    }

    private void togglePasswordVisibility() {
        txtPassword.setEchoChar(
                chkShowPassword.isSelected() ? (char) 0 : passwordEchoChar
        );
    }

    private void attemptLogin(ActionEvent event) {
        if (!btnLogin.isEnabled()) {
            return;
        }

        String username = txtUsername.getText().trim();
        char[] password = txtPassword.getPassword();

        btnLogin.setEnabled(false);
        btnLogin.setText("SIGNING IN...");

        try {
            AuthManager.AuthenticationResult result =
                    authManager.authenticate(username, password);

            if (!result.authenticated()) {
                showError(result.message());
                txtPassword.selectAll();
                txtPassword.requestFocusInWindow();
                return;
            }

            clearError();
            mainFrame.onLoginSuccess(
                    result.staffId(),
                    result.fullName(),
                    result.role()
            );
        } catch (SQLException exception) {
            exception.printStackTrace();
            showError("Unable to connect to the database. Please try again.");
        } finally {
            Arrays.fill(password, '\0');
            btnLogin.setText("SIGN IN");
            updateLoginButtonState();
        }
    }

    private void showError(String message) {
        lblLoginError.setText(message == null || message.isBlank() ? " " : message);
    }

    private void clearError() {
        lblLoginError.setText(" ");
    }

    /**
     * Called by MainJframe when the login card is shown again after logout.
     */
    public void refreshData() {
        txtUsername.setText("");
        txtPassword.setText("");
        chkShowPassword.setSelected(false);
        txtPassword.setEchoChar(passwordEchoChar);
        clearError();
        updateLoginButtonState();
        SwingUtilities.invokeLater(() -> txtUsername.requestFocusInWindow());
    }


    /** Keeps the branding/login split at 45% / 55% while resizing. */
    private static final class TwoColumnLayout implements LayoutManager {

        private final double leftRatio;

        private TwoColumnLayout(double leftRatio) {
            this.leftRatio = leftRatio;
        }

        @Override
        public void addLayoutComponent(String name, java.awt.Component comp) {
        }

        @Override
        public void removeLayoutComponent(java.awt.Component comp) {
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {
            return new Dimension(1280, 800);
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            return new Dimension(900, 600);
        }

        @Override
        public void layoutContainer(Container parent) {
            if (parent.getComponentCount() < 2) {
                return;
            }

            Insets insets = parent.getInsets();
            int width = Math.max(0, parent.getWidth() - insets.left - insets.right);
            int height = Math.max(0, parent.getHeight() - insets.top - insets.bottom);
            int leftWidth = (int) Math.round(width * leftRatio);

            parent.getComponent(0).setBounds(
                    insets.left,
                    insets.top,
                    leftWidth,
                    height
            );
            parent.getComponent(1).setBounds(
                    insets.left + leftWidth,
                    insets.top,
                    width - leftWidth,
                    height
            );
        }
    }

    /** Paints the subtle decorative circles from the Stitch branding panel. */
    private static final class BrandingPanel extends JPanel {

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                Composite originalComposite = g2.getComposite();
                g2.setColor(AppTheme.PRIMARY);

                g2.setComposite(AlphaComposite.SrcOver.derive(0.20f));
                int topSize = Math.max(210, getWidth() / 2);
                g2.fillOval(
                        getWidth() - topSize + 48,
                        -topSize / 2,
                        topSize,
                        topSize
                );

                g2.setComposite(AlphaComposite.SrcOver.derive(0.10f));
                int bottomSize = Math.max(300, getWidth() * 3 / 4);
                g2.fillOval(
                        -bottomSize / 2,
                        getHeight() - bottomSize / 2,
                        bottomSize,
                        bottomSize
                );

                g2.setComposite(originalComposite);
            } finally {
                g2.dispose();
            }
        }
    }
}
