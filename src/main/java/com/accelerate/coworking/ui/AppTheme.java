package com.accelerate.coworking.ui;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.InsetsUIResource;

/**
 * Shared visual constants and FlatLaf defaults for the whole application.
 *
 * Keep brand colors, spacing, fonts, and component sizes here so every panel
 * follows the same design system. Panels should not repeat hex values.
 */
public final class AppTheme {

    private AppTheme() {
    }

    // Accelerate brand palette
    public static final Color PRIMARY = new Color(0x1B, 0x3A, 0x6B);
    public static final Color PRIMARY_DARK = new Color(0x00, 0x24, 0x52);
    public static final Color ACCENT = new Color(0xF5, 0x82, 0x1F);
    public static final Color ACCENT_DARK = new Color(0x96, 0x49, 0x00);

    // Neutral palette
    public static final Color BACKGROUND = new Color(0xFA, 0xF9, 0xFE);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TABLE_HEADER = new Color(0xF3, 0xF3, 0xF3);
    public static final Color BORDER = new Color(0xE0, 0xE0, 0xE0);
    public static final Color TEXT = new Color(0x1A, 0x1B, 0x1F);
    public static final Color TEXT_MUTED = new Color(0x44, 0x47, 0x4F);
    public static final Color DISABLED_BACKGROUND = new Color(0xE3, 0xE2, 0xE7);

    // Semantic colors
    public static final Color ERROR = new Color(0xBA, 0x1A, 0x1A);
    public static final Color SUCCESS = new Color(0x2E, 0x7D, 0x32);
    public static final Color WARNING = new Color(0x96, 0x49, 0x00);

    // Status badge colors
    public static final Color CONFIRMED_BG = new Color(0xD7, 0xE2, 0xFF);
    public static final Color CONFIRMED_FG = PRIMARY;
    public static final Color PENDING_BG = new Color(0xFF, 0xDC, 0xC6);
    public static final Color PENDING_FG = WARNING;
    public static final Color CANCELLED_BG = new Color(0xFF, 0xDA, 0xD6);
    public static final Color CANCELLED_FG = ERROR;
    public static final Color COMPLETED_BG = DISABLED_BACKGROUND;
    public static final Color COMPLETED_FG = TEXT_MUTED;

    // Typography — Segoe UI closely matches the Stitch design on Windows.
    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font TITLE_FONT = new Font(FONT_FAMILY, Font.BOLD, 18);
    public static final Font SUBTITLE_FONT = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font LABEL_FONT = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font LABEL_BOLD_FONT = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font BODY_FONT = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font BUTTON_FONT = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font STATUS_FONT = new Font(FONT_FAMILY, Font.PLAIN, 12);

    // Shared spacing and sizing
    public static final int OUTER_MARGIN = 20;
    public static final int SECTION_GAP = 16;
    public static final int COMPONENT_GAP = 8;
    public static final int CONTROL_HEIGHT = 35;
    public static final int BUTTON_MIN_WIDTH = 120;
    public static final int BUTTON_HEIGHT = 35;
    public static final int TABLE_ROW_HEIGHT = 30;

    public static final Dimension BUTTON_SIZE =
            new Dimension(BUTTON_MIN_WIDTH, BUTTON_HEIGHT);

    /**
     * Installs FlatLaf and shared defaults. Call exactly once before creating
     * any JFrame or JPanel.
     */
    public static void install() {
        FlatLightLaf.setup();

        FontUIResource baseFont = new FontUIResource(BODY_FONT);
        UIManager.put("defaultFont", baseFont);
        UIManager.put("Label.font", baseFont);
        UIManager.put("Button.font", new FontUIResource(BUTTON_FONT));
        UIManager.put("TextField.font", baseFont);
        UIManager.put("PasswordField.font", baseFont);
        UIManager.put("ComboBox.font", baseFont);
        UIManager.put("Spinner.font", baseFont);
        UIManager.put("Table.font", baseFont);
        UIManager.put("TableHeader.font", new FontUIResource(LABEL_BOLD_FONT));

        // FlatLaf client defaults. Unknown keys are harmless on older builds.
        UIManager.put("Component.arc", 4);
        UIManager.put("Button.arc", 4);
        UIManager.put("TextComponent.arc", 3);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Button.minimumWidth", BUTTON_MIN_WIDTH);
        UIManager.put("Button.margin", new InsetsUIResource(5, 12, 5, 12));
        UIManager.put("TextField.margin", new InsetsUIResource(5, 8, 5, 8));
        UIManager.put("PasswordField.margin", new InsetsUIResource(5, 8, 5, 8));
        UIManager.put("ComboBox.padding", new InsetsUIResource(4, 8, 4, 8));
        UIManager.put("Table.rowHeight", TABLE_ROW_HEIGHT);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", true);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("TableHeader.background", TABLE_HEADER);
        UIManager.put("TableHeader.foreground", TEXT);
        UIManager.put("Table.selectionBackground", new Color(0xFF, 0xED, 0xDD));
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Separator.foreground", BORDER);
    }

    public static Insets outerInsets() {
        return new Insets(
                OUTER_MARGIN,
                OUTER_MARGIN,
                OUTER_MARGIN,
                OUTER_MARGIN
        );
    }
}
