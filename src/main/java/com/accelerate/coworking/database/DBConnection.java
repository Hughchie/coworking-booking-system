package com.accelerate.coworking.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public abstract class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3307/coworking_booking_system_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

   protected Connection con;
	    protected PreparedStatement ps;
	    protected Statement state;
	    protected ResultSet result;
	    
	    
	    public void connect(){
	        try{
	            Class.forName(DRIVER);
	            con = DriverManager.getConnection(URL, USER, PASSWORD);
	        }catch(ClassNotFoundException e){
	            System.out.println("Driver not found: " + e.getMessage());
	        }catch(SQLException e){
	            System.out.println("Connection failed: " + e.getMessage());
	        }
	    }
    }

