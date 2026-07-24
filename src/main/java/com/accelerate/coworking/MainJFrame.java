package com.accelerate.coworking;

import javax.swing.JFrame;

public class MainJFrame extends JFrame {

    public MainJFrame() {
        setTitle("Co-Working Space Booking & Wi-Fi Access Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        // TODO: add login panel / main content here
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            new MainJFrame().setVisible(true);
        });
    }
}