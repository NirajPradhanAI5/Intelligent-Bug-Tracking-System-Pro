package com.bugtracker.dao;

import com.bugtracker.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDeveloperDAO {

    // ADD developer to admin's team
    public boolean addDeveloperToAdmin(long adminId, long developerId) throws SQLException {
        String sql = "INSERT INTO admin_developer (admin_id, developer_id) VALUES (?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, adminId);
            pstmt.setLong(2, developerId);
            
            int rowsInserted = pstmt.executeUpdate();
            return rowsInserted > 0;
        }
    }

    // REMOVE developer from admin's team
    public boolean removeDeveloperFromAdmin(long adminId, long developerId) throws SQLException {
        String sql = "DELETE FROM admin_developer WHERE admin_id = ? AND developer_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, adminId);
            pstmt.setLong(2, developerId);
            
            int rowsDeleted = pstmt.executeUpdate();
            return rowsDeleted > 0;
        }
    }

    // REMOVE all developers from admin
    public boolean removeAllDevelopersFromAdmin(long adminId) throws SQLException {
        String sql = "DELETE FROM admin_developer WHERE admin_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, adminId);
            
            int rowsDeleted = pstmt.executeUpdate();
            return rowsDeleted > 0;
        }
    }

    // GET all developers for an admin
    public List<Long> getDevelopersForAdmin(long adminId) throws SQLException {
        String sql = "SELECT developer_id FROM admin_developer WHERE admin_id = ?";
        List<Long> developerIds = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, adminId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                developerIds.add(rs.getLong("developer_id"));
            }
        }
        return developerIds;
    }

    // GET all admins for a developer
    public List<Long> getAdminsForDeveloper(long developerId) throws SQLException {
        String sql = "SELECT admin_id FROM admin_developer WHERE developer_id = ?";
        List<Long> adminIds = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, developerId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                adminIds.add(rs.getLong("admin_id"));
            }
        }
        return adminIds;
    }

    // CHECK if developer is assigned to admin
    public boolean isDeveloperAssignedToAdmin(long adminId, long developerId) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM admin_developer WHERE admin_id = ? AND developer_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, adminId);
            pstmt.setLong(2, developerId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
        }
        return false;
    }

    // REMOVE all mappings for a developer (when developer is deleted)
    public boolean removeAllAdminsForDeveloper(long developerId) throws SQLException {
        String sql = "DELETE FROM admin_developer WHERE developer_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, developerId);
            
            int rowsDeleted = pstmt.executeUpdate();
            return rowsDeleted > 0;
        }
    }

    // COUNT developers for an admin
    public int countDevelopersForAdmin(long adminId) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM admin_developer WHERE admin_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, adminId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
        }
        return 0;
    }
}