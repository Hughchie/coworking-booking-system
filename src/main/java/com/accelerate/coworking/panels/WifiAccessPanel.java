package com.accelerate.coworking.panels;

import com.accelerate.coworking.MainJframe;

public class WifiAccessPanel extends javax.swing.JPanel {

    private final MainJframe mainFrame;

    public WifiAccessPanel(MainJframe mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 600, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Called by MainJframe every time this panel's card is shown.
    // TODO: re-query the database here once this panel's real logic is built.
    public void refreshData() {
    }

    // Called by MainJframe.goToWifiAccess(int) — pre-loads this panel
    // scoped to a specific booking, e.g. when jumping here from
    // BookingListPanel's "Generate Wi-Fi" action.
    // TODO: implement — look up the booking and populate the form/table.
    public void loadForBooking(int bookingId) {
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
