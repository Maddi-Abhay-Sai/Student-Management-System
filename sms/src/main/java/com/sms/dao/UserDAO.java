package com.sms.dao;

import com.sms.model.User;
import com.sms.util.DBConnection; // adjust package if your DBConnection is elsewhere

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    /**
     * Authenticate username/password. Returns User object if OK, otherwise null.
     * Note: this uses plain password compare (for learning). Use hashed passwords in production.
     */
    public User authenticate(String username, String password) {
        String sql = "SELECT id, username, password, fullname, role FROM admin WHERE username = ? AND password = ?";
        // note: your DB table earlier was named 'admin' — adjust if you used 'users'
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password"));
                    u.setFullname(rs.getString("fullname") != null ? rs.getString("fullname") : rs.getString("username"));
                    u.setRole(rs.getString("role") != null ? rs.getString("role") : "admin");
                    return u;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
