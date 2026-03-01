/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author shyam
 */

import java.sql.*;

public class DBConnection {
    public static Connection getConnection(){
        try{
            String url = "jdbc:postgresql://localhost:5432/resource_monitor";
            String user = "admin";
            String password = "password";
            return DriverManager.getConnection(url,user,password);
        }catch(SQLException se){
            System.out.println("Connection Failed: "+se);
            return null;
        }
    }
}
