package com.accelerate.coworking.dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

import com.accelerate.coworking.database.DBConnection;

public class BookingDAO extends DBConnection {
    public void createBooking(
            int client_id,
            int room_id,
            int staff_id,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            int noOfParticipants,
            String status) {
        try {
            connect();

            String query = "INSERT INTO bookings (client_id, room_id, staff_id, booking_date, start_time, end_time, no_of_participants, status) VALUES (?,?,?,?,?,?,?,?)";

            ps = con.prepareStatement(query);

            ps.setInt(1, client_id);
            ps.setInt(2, room_id);
            ps.setInt(3, staff_id);
            ps.setDate(4, java.sql.Date.valueOf(bookingDate));
            ps.setTime(5, java.sql.Time.valueOf(startTime));
            ps.setTime(6, java.sql.Time.valueOf(endTime));
            ps.setInt(7, noOfParticipants);
            ps.setString(8, status);

            ps.executeUpdate();

            System.out.println("--Succesully Added!--");
            con.close();

        } catch (SQLException e) {
            System.out.println(e);
            System.out.println("Failed!");
        }
    }

}
