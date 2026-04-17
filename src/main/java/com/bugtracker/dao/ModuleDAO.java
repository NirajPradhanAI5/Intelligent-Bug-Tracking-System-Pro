package com.bugtracker.dao;

import com.bugtracker.model.Module;
import com.bugtracker.util.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ModuleDAO {

    // CREATE
    public boolean createModule(Module module) throws SQLException {
        String sql = "INSERT INTO module (name, description, owner, core_module, criticality_level) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, module.getName());
            pstmt.setString(2, module.getDescription());
            pstmt.setString(3, module.getOwner());
            pstmt.setBoolean(4, module.isCoreModule());
            pstmt.setString(5, module.getCriticalityLevel());
            
            int rowsInserted = pstmt.executeUpdate();
            return rowsInserted > 0;
        }
    }

    // READ by ID
    public Module getModuleById(long id) throws SQLException {
        String sql = "SELECT * FROM module WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToModule(rs);
            }
        }
        return null;
    }

    // READ by NAME
    public Module getModuleByName(String name) throws SQLException {
        String sql = "SELECT * FROM module WHERE name = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToModule(rs);
            }
        }
        return null;
    }

    // READ ALL
    public List<Module> getAllModules() throws SQLException {
        String sql = "SELECT * FROM module";
        List<Module> modules = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                modules.add(mapResultSetToModule(rs));
            }
        }
        return modules;
    }

    // UPDATE
    public boolean updateModule(Module module) throws SQLException {
        String sql = "UPDATE module SET description = ?, owner = ?, core_module = ?, criticality_level = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, module.getDescription());
            pstmt.setString(2, module.getOwner());
            pstmt.setBoolean(3, module.isCoreModule());
            pstmt.setString(4, module.getCriticalityLevel());
            pstmt.setLong(5, module.getId());
            
            int rowsUpdated = pstmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    // DELETE
    public boolean deleteModule(long id) throws SQLException {
        String sql = "DELETE FROM module WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            int rowsDeleted = pstmt.executeUpdate();
            return rowsDeleted > 0;
        }
    }

    // CHECK MODULE NAME EXISTS
    public boolean moduleNameExists(String name) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM module WHERE name = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
        }
        return false;
    }

    // Helper method to map ResultSet to Module object
    private Module mapResultSetToModule(ResultSet rs) throws SQLException {
        Module module = new Module();
        module.setId(rs.getLong("id"));
        module.setName(rs.getString("name"));
        module.setDescription(rs.getString("description"));
        module.setOwner(rs.getString("owner"));
        module.setCoreModule(rs.getBoolean("core_module"));
        module.setCriticalityLevel(rs.getString("criticality_level"));
        
        Timestamp createdAtTs = rs.getTimestamp("created_at");
        if (createdAtTs != null) {
            module.setCreatedAt(createdAtTs.toLocalDateTime());
        }
        
        Timestamp updatedAtTs = rs.getTimestamp("updated_at");
        if (updatedAtTs != null) {
            module.setUpdatedAt(updatedAtTs.toLocalDateTime());
        }
        
        return module;
    }
}
