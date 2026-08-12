package com.accelerate.coworking.dao;

import com.accelerate.coworking.util.PasswordUtil;
import java.sql.SQLException;
import com.accelerate.coworking.database.DBConnection;

public class StaffDAO extends DBConnection {
	public void createStaff(String name, String username, String password, String role, boolean isActive) {
		try {
			connect();
			// Check if username already exists
			String checkQuery = "SELECT username FROM users WHERE username = ?";
			ps = con.prepareStatement(checkQuery);
			ps.setString(1, username);
			result = ps.executeQuery();

			if (result.next()) {
				System.out.println("Username already taken.");
				con.close();
			} else {

				// Hash the password before storing
				String hashedPassword = PasswordUtil.hashPassword(password);
				String query = "INSERT INTO staff ( name, username, password, role, isActive) VALUES(?,?,?,?,?)";

				ps = con.prepareStatement(query);

				ps.setString(1, name);
				ps.setString(2, username);
				ps.setString(3, hashedPassword);
				ps.setString(4, role);
				ps.setBoolean(5, isActive);

				ps.executeUpdate();

				System.out.println("--Succesully Added!--");
				con.close();
			}

		} catch (SQLException e) {
			System.out.println(e);
			System.out.println("Failed!");

		}

	}

}
