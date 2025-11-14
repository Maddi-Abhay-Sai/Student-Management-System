package com.sms.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBTest {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/sms_db";  // DB name
        String user = "root";   // change if yours is different
        String pass = "Abhi"; // change to your password

        try {
            Connection con = DriverManager.getConnection(url, user, pass);
            System.out.println("✅ Database Connected Successfully!");

        } catch (Exception e) {
            System.out.println("❌ Connection Failed!");
            e.printStackTrace();
        }
    }
}
