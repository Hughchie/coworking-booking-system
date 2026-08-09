package com.accelerate.coworking.dao;

import java.time.LocalDateTime;
import java.sql.SQLException;
import java.sql.Timestamp;

import com.accelerate.coworking.database.DBConnection;

public class WifiAccessDAO extends DBConnection {

    public void createAccess(
            int client_id,
            int booking_id,
            int staff_id,
            String accessCode,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String status) {

        try {
            connect();

            String query = "INSERT INTO wifi_access "
                    + "(client_id, booking_id, staff_id, access_code, start_time, end_time, status) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";

            ps = con.prepareStatement(query);

            ps.setInt(1, client_id);
            ps.setInt(2, booking_id);
            ps.setInt(3, staff_id);
            ps.setString(4, accessCode);
            ps.setTimestamp(5, Timestamp.valueOf(startTime));
            ps.setTimestamp(6, Timestamp.valueOf(endTime));
            ps.setString(7, status);

            ps.executeUpdate();

            System.out.println("Successfully Added!");

            con.close();

        } catch (SQLException e) {
            System.out.println(e);
            System.out.println("Failed!");
        }
    }
}