package com.accelerate.coworking.dao;

import java.sql.SQLException;

import com.accelerate.coworking.database.DBConnection;

public class ClientDAO extends DBConnection {
    public void creatClient(String name, String contactInfo, String company) {
        try {
            connect();
            String query = "INSERT INTO  clients (name, contact_info, company) VALUES (?,?,?)";

            ps = con.prepareStatement(query);

            ps.setString(1, name);
            ps.setString(2, contactInfo);
            ps.setString(3, company);

            ps.executeUpdate();

            System.out.println("--Succesully Added!--");
            con.close();

        } catch (SQLException e) {
            System.out.println(e);
            System.out.println("Failed!");

        }
    }

}
