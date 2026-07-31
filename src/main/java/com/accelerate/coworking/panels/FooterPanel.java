package com.accelerate.coworking.panels;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;

/**
 * FooterPanel — bottom status/links strip. Fully independent of
 * SidebarPanel; owns none of the sidebar's layout, doesn't reference
 * SidebarPanel, and vice versa. It must be docked SOUTH inside a
 * wrapper that sits next to (not under) SidebarPanel in MainJframe —
 * see the wiring notes below.
 *
 * Height uses the same 35px constant as SidebarPanel.WIDTH is a
 * constant, so the two never drift out of sync if either changes.
 */
public class FooterPanel extends JPanel {

    public static final int HEIGHT = 35; // single source of truth for footer height

    private static final Color COLOR_FOOTER_BG = new Color(0xEE, 0xEE, 0xEE);
    private static final Color COLOR_FOOTER_BORDER = new Color(0xE0, 0xE0, 0xE0);
    private static final Color COLOR_FOOTER_TEXT = new Color(0x44, 0x47, 0x4F);
    private static final Color COLOR_STATUS_OK = new Color(0x2E, 0x7D, 0x32);   // green
    private static final Color COLOR_STATUS_DOWN = new Color(0xBA, 0x1A, 0x1A); // error red

    public FooterPanel() {
        buildFooter();
    }

    private void buildFooter() {
        setLayout(new BorderLayout());
        setBackground(COLOR_FOOTER_BG);
        setBorder(new javax.swing.border.CompoundBorder(
                new MatteBorder(1, 0, 0, 0, COLOR_FOOTER_BORDER),
                new EmptyBorder(0, 20, 0, 20)));
        setPreferredSize(new Dimension(0, HEIGHT));
        setMinimumSize(new Dimension(0, HEIGHT));

        JLabel lblCopyright = new JLabel("\u00A9 Accelerate Integrated Solutions");
        lblCopyright.setForeground(COLOR_FOOTER_TEXT);
        lblCopyright.setFont(new Font("Segoe UI", Font.PLAIN, 12)); // TODO: Hanken Grotesk, status-label 12pt

        add(lblCopyright, BorderLayout.WEST);
        add(buildStatusIndicator(), BorderLayout.EAST);
    }

    /**
     * Small green dot + "System Status: Operational" label. Color is
     * driven by isOperational so a future health-check hook can flip it
     * red/gray without touching layout code.
     */
    private JPanel buildStatusIndicator() {
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        statusPanel.setBackground(COLOR_FOOTER_BG);

        boolean isOperational = true; // TODO: wire to a real health check when one exists

        JLabel dot = new JLabel("\u25CF"); // filled circle
        dot.setForeground(isOperational ? COLOR_STATUS_OK : COLOR_STATUS_DOWN);
        dot.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        JLabel statusLabel = new JLabel("System Status: " + (isOperational ? "Operational" : "Down"));
        statusLabel.setForeground(COLOR_FOOTER_TEXT);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        statusPanel.add(dot);
        statusPanel.add(statusLabel);
        return statusPanel;
    }
}