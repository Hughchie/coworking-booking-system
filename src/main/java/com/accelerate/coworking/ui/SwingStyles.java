package com.accelerate.coworking.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;

/**
 * Reusable component styling helpers.
 *
 * Call these methods after initComponents() so NetBeans remains responsible
 * for layout while this class remains responsible for appearance.
 */
public final class SwingStyles {

    private SwingStyles() {
    }

    public static void styleTitle(JLabel label) {
        label.setFont(AppTheme.TITLE_FONT);
        label.setForeground(AppTheme.PRIMARY_DARK);
    }

    public static void styleSubtitle(JLabel label) {
        label.setFont(AppTheme.SUBTITLE_FONT);
        label.setForeground(AppTheme.TEXT_MUTED);
    }

    public static void styleFieldLabel(JLabel label) {
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(Font.BOLD, 12f));
        label.setForeground(AppTheme.TEXT_MUTED);
    }

    public static void styleStatusLabel(JLabel label) {
        label.setFont(AppTheme.STATUS_FONT);
        label.setForeground(AppTheme.TEXT_MUTED);
    }

    public static void showStatus(JLabel label, String message) {
        styleStatusLabel(label);
        label.setText(message == null || message.isBlank() ? " " : message);
    }

    public static void showSuccess(JLabel label, String message) {
        label.setFont(AppTheme.STATUS_FONT);
        label.setForeground(AppTheme.SUCCESS);
        label.setText(message);
    }

    public static void showError(JLabel label, String message) {
        label.setFont(AppTheme.STATUS_FONT);
        label.setForeground(AppTheme.ERROR);
        label.setText(message);
    }

    public static void stylePrimaryButton(JButton button) {
        styleButtonBase(button);
        button.setBackground(AppTheme.PRIMARY_DARK);
        button.setForeground(Color.WHITE);
        button.putClientProperty(
                "FlatLaf.style",
                "background: #002452; foreground: #FFFFFF; focusedBorderColor: #002452"
        );
    }

    public static void styleAccentButton(JButton button) {
        styleButtonBase(button);
        button.setBackground(AppTheme.ACCENT);
        button.setForeground(Color.WHITE);
        button.putClientProperty(
                "FlatLaf.style",
                "background: #F5821F; foreground: #FFFFFF; focusedBorderColor: #F5821F"
        );
    }

    public static void styleDangerButton(JButton button) {
        styleButtonBase(button);
        button.setBackground(AppTheme.ERROR);
        button.setForeground(Color.WHITE);
        button.putClientProperty(
                "FlatLaf.style",
                "background: #BA1A1A; foreground: #FFFFFF; focusedBorderColor: #BA1A1A"
        );
    }

    public static void styleSecondaryButton(JButton button) {
        styleButtonBase(button);
        button.setBackground(AppTheme.SURFACE);
        button.setForeground(AppTheme.TEXT);
        button.putClientProperty(
                "FlatLaf.style",
                "background: #FFFFFF; foreground: #1A1B1F; borderColor: #747780"
        );
    }

    public static void styleButtonBase(JButton button) {
        button.setFont(AppTheme.BUTTON_FONT);
        button.setFocusable(false);
        button.setMinimumSize(AppTheme.BUTTON_SIZE);
        button.setPreferredSize(AppTheme.BUTTON_SIZE);
        button.setMargin(new Insets(5, 12, 5, 12));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    public static void setButtonWidth(JButton button, int width) {
        int safeWidth = Math.max(width, AppTheme.BUTTON_MIN_WIDTH);
        Dimension size = new Dimension(safeWidth, AppTheme.BUTTON_HEIGHT);
        button.setMinimumSize(size);
        button.setPreferredSize(size);
    }

    public static void styleInput(JTextField field) {
        field.setFont(AppTheme.BODY_FONT);
        setControlHeight(field);
    }

    public static void styleInput(JComboBox<?> comboBox) {
        comboBox.setFont(AppTheme.BODY_FONT);
        setControlHeight(comboBox);
    }

    public static void styleInput(JSpinner spinner) {
        spinner.setFont(AppTheme.BODY_FONT);
        setControlHeight(spinner);
    }

    private static void setControlHeight(JComponent component) {
        Dimension preferred = component.getPreferredSize();
        component.setPreferredSize(new Dimension(
                Math.max(preferred.width, 80),
                AppTheme.CONTROL_HEIGHT
        ));
        component.setMinimumSize(new Dimension(50, AppTheme.CONTROL_HEIGHT));
    }

    public static void styleSectionPanel(JPanel panel) {
        panel.setOpaque(true);
        panel.setBackground(AppTheme.SURFACE);
        panel.setBorder(sectionBorder());
    }

    public static Border sectionBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );
    }

    public static void styleTable(JTable table, JScrollPane scrollPane) {
        table.setFont(AppTheme.BODY_FONT);
        table.setRowHeight(AppTheme.TABLE_ROW_HEIGHT);
        table.setFillsViewportHeight(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        table.setGridColor(AppTheme.BORDER);
        table.setSelectionBackground(new Color(0xFF, 0xED, 0xDD));
        table.setSelectionForeground(AppTheme.TEXT);
        table.setIntercellSpacing(new Dimension(1, 1));

        JTableHeader header = table.getTableHeader();
        header.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(12f));
        header.setBackground(AppTheme.TABLE_HEADER);
        header.setForeground(AppTheme.TEXT);
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);

        scrollPane.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        scrollPane.getViewport().setBackground(AppTheme.SURFACE);
    }
}
