package com.accelerate.coworking.panels;

import com.accelerate.coworking.ui.AppTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/** Global footer displayed only after login. */
public class FooterPanel extends JPanel {

    public static final int HEIGHT = 35;

    private static final Color FOOTER_BACKGROUND = new Color(0xEE, 0xEE, 0xEE);
    private static final Color FOOTER_TEXT = new Color(0x44, 0x47, 0x4F);

    public FooterPanel() {
        buildFooter();
    }

    private void buildFooter() {
        setLayout(new BorderLayout());
        setBackground(FOOTER_BACKGROUND);
        setPreferredSize(new Dimension(0, HEIGHT));
        setMinimumSize(new Dimension(0, HEIGHT));
        setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, AppTheme.BORDER),
                new EmptyBorder(0, 20, 0, 20)
        ));

        JLabel copyright = createFooterLabel(
                "© 2026 Accelerate Integrated Solutions"
        );

        JPanel links = new JPanel();
        links.setOpaque(false);
        links.setLayout(new BoxLayout(links, BoxLayout.X_AXIS));
        links.add(createFooterLabel("System Status: Operational"));
        links.add(Box.createHorizontalStrut(20));
        links.add(createFooterLabel("Support"));
        links.add(Box.createHorizontalStrut(20));
        links.add(createFooterLabel("Privacy Policy"));

        add(copyright, BorderLayout.WEST);
        add(links, BorderLayout.EAST);
    }

    private JLabel createFooterLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(FOOTER_TEXT);
        label.setFont(new Font(AppTheme.FONT_FAMILY, Font.PLAIN, 12));
        return label;
    }
}
