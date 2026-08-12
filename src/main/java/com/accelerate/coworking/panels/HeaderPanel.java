package com.accelerate.coworking.panels;

import com.accelerate.coworking.AppConstants;
import com.accelerate.coworking.MainJframe;
import com.accelerate.coworking.ui.AppTheme;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.Box;
import javax.swing.BoxLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Shared application header based on the approved Stitch application shell.
 * Clicking the brand returns the user to HomePanel/Dashboard.
 */
public class HeaderPanel extends JPanel {

    public static final int HEIGHT = 64;

    private static final Color HEADER_BACKGROUND = AppTheme.PRIMARY;
    private MainJframe mainFrame;
    private final JPanel brandPanel = new JPanel();

    public HeaderPanel() {
        buildHeader();
    }

    public void setMainFrame(MainJframe mainFrame) {
        this.mainFrame = mainFrame;
    }

    private void buildHeader() {
        setLayout(new BorderLayout());
        setBackground(HEADER_BACKGROUND);
        setPreferredSize(new Dimension(0, HEIGHT));
        setMinimumSize(new Dimension(0, HEIGHT));
        setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.X_AXIS));
        brandPanel.setOpaque(false);
        brandPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        brandPanel.setToolTipText("Go to Dashboard");

        JLabel logo = new JLabel(new RocketIcon(22), SwingConstants.CENTER);
        logo.setOpaque(true);
        logo.setBackground(AppTheme.ACCENT_DARK);
        logo.setPreferredSize(new Dimension(36, 36));
        logo.setMinimumSize(new Dimension(36, 36));
        logo.setMaximumSize(new Dimension(36, 36));

        JLabel companyName = new JLabel("Accelerate Integrated Solutions");
        companyName.setForeground(Color.WHITE);
        companyName.setFont(new Font(AppTheme.FONT_FAMILY, Font.BOLD, 22));

        logo.setAlignmentY(Component.CENTER_ALIGNMENT);
        companyName.setAlignmentY(Component.CENTER_ALIGNMENT);

        brandPanel.add(logo);
        brandPanel.add(Box.createHorizontalStrut(10));
        brandPanel.add(companyName);

        brandPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (mainFrame != null) {
                    mainFrame.showCard(AppConstants.CARD_HOME);
                }
            }

        });

        add(brandPanel, BorderLayout.WEST);
    }

    /** Simple vector rocket icon so no external image file is required. */
    private static final class RocketIcon implements Icon {

        private final int size;

        private RocketIcon(int size) {
            this.size = size;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(java.awt.Component component, Graphics graphics, int x, int y) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                Path2D body = new Path2D.Double();
                body.moveTo(size * 0.30, size * 0.64);
                body.curveTo(size * 0.34, size * 0.34, size * 0.55, size * 0.16, size * 0.78, size * 0.13);
                body.curveTo(size * 0.75, size * 0.36, size * 0.57, size * 0.57, size * 0.28, size * 0.70);
                body.closePath();
                g2.draw(body);

                g2.drawOval((int) (size * 0.50), (int) (size * 0.29),
                        (int) (size * 0.14), (int) (size * 0.14));

                Path2D leftFin = new Path2D.Double();
                leftFin.moveTo(size * 0.34, size * 0.55);
                leftFin.lineTo(size * 0.16, size * 0.59);
                leftFin.lineTo(size * 0.28, size * 0.72);
                g2.draw(leftFin);

                Path2D lowerFin = new Path2D.Double();
                lowerFin.moveTo(size * 0.45, size * 0.67);
                lowerFin.lineTo(size * 0.42, size * 0.84);
                lowerFin.lineTo(size * 0.58, size * 0.72);
                g2.draw(lowerFin);

                g2.drawLine((int) (size * 0.23), (int) (size * 0.76),
                        (int) (size * 0.15), (int) (size * 0.84));
                g2.drawLine((int) (size * 0.31), (int) (size * 0.78),
                        (int) (size * 0.24), (int) (size * 0.91));
            } finally {
                g2.dispose();
            }
        }
    }
}
