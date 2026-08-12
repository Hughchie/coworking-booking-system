package com.accelerate.coworking.dao;

import java.sql.SQLException;
import com.accelerate.coworking.database.DBConnection;

public class RoomDAO extends DBConnection {
    public void createRoom(String roomType, int capacity, String amenities, String status) {
        try {
            connect();
            String query = "INSERT INTO rooms (room_type, capacity, amenities, status) VALUES (?,?,?,?)";

            ps = con.prepareStatement(query);

            ps.setString(1, roomType);
            ps.setInt(2, capacity);
            ps.setString(3, amenities);
            ps.setString(4, status);

            ps.executeUpdate();

            System.out.println("--Succesully Added!--");
            con.close();

        } catch (SQLException e) {
            System.out.println(e);
            System.out.println("Failed");
        }
    }

}
