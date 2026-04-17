package com.bugtracker.dao;

import com.bugtracker.model.Developer;
import com.bugtracker.util.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DeveloperDAO {

    // CREATE
    public boolean createDeveloper(Developer developer) throws SQLException {
        String sql = "INSERT INTO developer (username, password_hash, full_name, email, phone_number, role, active, locked, position) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, developer.getUsername());
            pstmt.setString(2, developer.getPasswordHash());
            pstmt.setString(3, developer.getFullName());
            pstmt.setString(4, developer.getEmail());
            pstmt.setString(5, developer.getPhoneNumber());
            pstmt.setString(6, developer.getRole());
            pstmt.setBoolean(7, developer.isActive());
            pstmt.setBoolean(8, developer.isLocked());
            pstmt.setString(9, developer.getPosition());
            
            int rowsInserted = pstmt.executeUpdate();
            return rowsInserted > 0;
        }
    }

    // READ by ID
    public Developer getDeveloperById(long id) throws SQLException {
        String sql = "SELECT * FROM developer WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToDeveloper(rs);
            }
        }
        return null;
    }

    // READ by USERNAME
    public Developer getDeveloperByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM developer WHERE username = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToDeveloper(rs);
            }
        }
        return null;
    }

    // READ ALL
    public List<Developer> getAllDevelopers() throws SQLException {
        String sql = "SELECT * FROM developer";
        List<Developer> developers = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                developers.add(mapResultSetToDeveloper(rs));
            }
        }
        return developers;
    }

    // UPDATE
    public boolean updateDeveloper(Developer developer) throws SQLException {
        String sql = "UPDATE developer SET full_name = ?, email = ?, phone_number = ?, active = ?, locked = ?, position = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, developer.getFullName());
            pstmt.setString(2, developer.getEmail());
            pstmt.setString(3, developer.getPhoneNumber());
            pstmt.setBoolean(4, developer.isActive());
            pstmt.setBoolean(5, developer.isLocked());
            pstmt.setString(6, developer.getPosition());
            pstmt.setLong(7, developer.getId());
            
            int rowsUpdated = pstmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    // UPDATE PASSWORD
    public boolean updatePassword(long id, String newPasswordHash) throws SQLException {
        String sql = "UPDATE developer SET password_hash = ? WHERE id = ?";
        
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
        String sql = "UPDATE developer SET last_login_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            int rowsUpdated = pstmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    // DELETE
    public boolean deleteDeveloper(long id) throws SQLException {
        String sql = "DELETE FROM developer WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            int rowsDeleted = pstmt.executeUpdate();
            return rowsDeleted > 0;
        }
    }

    // CHECK USERNAME EXISTS
    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM developer WHERE username = ?";
        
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
        String sql = "SELECT COUNT(*) as count FROM developer WHERE email = ?";
        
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

    // Helper method to map ResultSet to Developer object
    private Developer mapResultSetToDeveloper(ResultSet rs) throws SQLException {
        Developer developer = new Developer();
        developer.setId(rs.getLong("id"));
        developer.setUsername(rs.getString("username"));
        developer.setPasswordHash(rs.getString("password_hash"));
        developer.setFullName(rs.getString("full_name"));
        developer.setEmail(rs.getString("email"));
        developer.setPhoneNumber(rs.getString("phone_number"));
        developer.setRole(rs.getString("role"));
        developer.setActive(rs.getBoolean("active"));
        developer.setLocked(rs.getBoolean("locked"));
        developer.setPosition(rs.getString("position"));
        
        Timestamp createdAtTs = rs.getTimestamp("created_at");
        if (createdAtTs != null) {
            developer.setCreatedAt(createdAtTs.toLocalDateTime());
        }
        
        Timestamp lastLoginTs = rs.getTimestamp("last_login_at");
        if (lastLoginTs != null) {
            developer.setLastLoginAt(lastLoginTs.toLocalDateTime());
        }
        
        return developer;
    }
}
