package com.accelerate.coworking;

import com.accelerate.coworking.panels.LoginPanel;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class MainJFrame extends JFrame {

    public MainJFrame() {
        setTitle("Co-Working Space Booking & Wi-Fi Access Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        // Starts on the login screen; swap panels here once other screens are wired in.
        add(new LoginPanel());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainJFrame().setVisible(true));
    }
}
