package com.bugtracker.dao;

import com.bugtracker.model.Admin;
import com.bugtracker.util.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    // CREATE
    public boolean createAdmin(Admin admin) throws SQLException {
        String sql = "INSERT INTO admin (username, password_hash, full_name, email, phone_number, role, active, locked) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, admin.getUsername());
            pstmt.setString(2, admin.getPasswordHash());
            pstmt.setString(3, admin.getFullName());
            pstmt.setString(4, admin.getEmail());
            pstmt.setString(5, admin.getPhoneNumber());
            pstmt.setString(6, admin.getRole());
            pstmt.setBoolean(7, admin.isActive());
            pstmt.setBoolean(8, admin.isLocked());
            
            int rowsInserted = pstmt.executeUpdate();
            return rowsInserted > 0;
        }
    }

    // READ by ID
    public Admin getAdminById(long id) throws SQLException {
        String sql = "SELECT * FROM admin WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToAdmin(rs);
            }
        }
        return null;
    }

    // READ by USERNAME
    public Admin getAdminByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM admin WHERE username = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToAdmin(rs);
            }
        }
        return null;
    }

    // READ ALL
    public List<Admin> getAllAdmins() throws SQLException {
        String sql = "SELECT * FROM admin";
        List<Admin> admins = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                admins.add(mapResultSetToAdmin(rs));
            }
        }
        return admins;
    }

    // UPDATE
    public boolean updateAdmin(Admin admin) throws SQLException {
        String sql = "UPDATE admin SET full_name = ?, email = ?, phone_number = ?, active = ?, locked = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, admin.getFullName());
            pstmt.setString(2, admin.getEmail());
            pstmt.setString(3, admin.getPhoneNumber());
            pstmt.setBoolean(4, admin.isActive());
            pstmt.setBoolean(5, admin.isLocked());
            pstmt.setLong(6, admin.getId());
            
            int rowsUpdated = pstmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    // UPDATE PASSWORD
    public boolean updatePassword(long id, String newPasswordHash) throws SQLException {
        String sql = "UPDATE admin SET password_hash = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newPasswordHash);
            pstmt.setLong(2, id);
            
            int rowsUpdated = pstmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    // UPDATE LAST LOGIN
    public boolean updateLastLogin(long id) throws SQLException {
        String sql = "UPDATE admin SET last_login_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            int rowsUpdated = pstmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    // DELETE
    public boolean deleteAdmin(long id) throws SQLException {
        String sql = "DELETE FROM admin WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            int rowsDeleted = pstmt.executeUpdate();
            return rowsDeleted > 0;
        }
    }

    // CHECK USERNAME EXISTS
    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM admin WHERE username = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
        }
        return false;
    }

    // CHECK EMAIL EXISTS
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM admin WHERE email = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
        }
        return false;
    }

    // Helper method to map ResultSet to Admin object
    private Admin mapResultSetToAdmin(ResultSet rs) throws SQLException {
        Admin admin = new Admin();
        admin.setId(rs.getLong("id"));
        admin.setUsername(rs.getString("username"));
        admin.setPasswordHash(rs.getString("password_hash"));
        admin.setFullName(rs.getString("full_name"));
        admin.setEmail(rs.getString("email"));
        admin.setPhoneNumber(rs.getString("phone_number"));
        admin.setRole(rs.getString("role"));
        admin.setActive(rs.getBoolean("active"));
        admin.setLocked(rs.getBoolean("locked"));
        
        Timestamp createdAtTs = rs.getTimestamp("created_at");
        if (createdAtTs != null) {
            admin.setCreatedAt(createdAtTs.toLocalDateTime());
        }
        
        Timestamp lastLoginTs = rs.getTimestamp("last_login_at");
        if (lastLoginTs != null) {
            admin.setLastLoginAt(lastLoginTs.toLocalDateTime());
        }
        
        return admin;
    }
}
