package com.bugtracker.dao;

import com.bugtracker.model.Bug;
import com.bugtracker.util.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BugDAO {

    // CREATE
    public long createBug(Bug bug) throws SQLException {
        String sql = "INSERT INTO bug (title, description, status, severity, priority, reporter_id, assignee_id, module_id, core_module, reopen_count, created_at, updated_at, due_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, bug.getTitle());
            pstmt.setString(2, bug.getDescription());
            pstmt.setString(3, bug.getStatus());
            pstmt.setString(4, bug.getSeverity());
            pstmt.setString(5, bug.getPriority());
            pstmt.setLong(6, bug.getReporterId());
            pstmt.setLong(7, bug.getAssigneeId());
            pstmt.setLong(8, bug.getModuleId());
            pstmt.setBoolean(9, bug.isCoreModule());
            pstmt.setInt(10, bug.getReopenCount());
            pstmt.setTimestamp(11, Timestamp.valueOf(bug.getCreatedAt()));
            pstmt.setTimestamp(12, Timestamp.valueOf(bug.getUpdatedAt()));
            if (bug.getDueDate() != null) {
                pstmt.setTimestamp(13, Timestamp.valueOf(bug.getDueDate()));
            } else {
                pstmt.setNull(13, Types.TIMESTAMP);
            }
            
            int rowsInserted = pstmt.executeUpdate();
            if (rowsInserted > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
            return -1;
        }
    }

    // READ by ID
    public Bug getBugById(long id) throws SQLException {
        String sql = "SELECT * FROM bug WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToBug(rs);
            }
        }
        return null;
    }

    // READ ALL
    public List<Bug> getAllBugs() throws SQLException {
        String sql = "SELECT * FROM bug ORDER BY created_at DESC";
        List<Bug> bugs = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                bugs.add(mapResultSetToBug(rs));
            }
        }
        return bugs;
    }

    // READ BY STATUS
    public List<Bug> getBugsByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM bug WHERE status = ? ORDER BY created_at DESC";
        List<Bug> bugs = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                bugs.add(mapResultSetToBug(rs));
            }
        }
        return bugs;
    }

    // READ BY SEVERITY
    public List<Bug> getBugsBySeverity(String severity) throws SQLException {
        String sql = "SELECT * FROM bug WHERE severity = ? ORDER BY created_at DESC";
        List<Bug> bugs = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, severity);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                bugs.add(mapResultSetToBug(rs));
            }
        }
        return bugs;
    }

    // READ BY ASSIGNEE
    public List<Bug> getBugsByAssignee(long assigneeId) throws SQLException {
        String sql = "SELECT * FROM bug WHERE assignee_id = ? ORDER BY created_at DESC";
        List<Bug> bugs = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, assigneeId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                bugs.add(mapResultSetToBug(rs));
            }
        }
        return bugs;
    }

    // READ BY MODULE
    public List<Bug> getBugsByModule(long moduleId) throws SQLException {
        String sql = "SELECT * FROM bug WHERE module_id = ? ORDER BY created_at DESC";
        List<Bug> bugs = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, moduleId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                bugs.add(mapResultSetToBug(rs));
            }
        }
        return bugs;
    }

    // UPDATE
    public boolean updateBug(Bug bug) throws SQLException {
        String sql = "UPDATE bug SET title = ?, description = ?, status = ?, severity = ?, priority = ?, assignee_id = ?, reopen_count = ?, updated_at = ?, due_date = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, bug.getTitle());
            pstmt.setString(2, bug.getDescription());
            pstmt.setString(3, bug.getStatus());
            pstmt.setString(4, bug.getSeverity());
            pstmt.setString(5, bug.getPriority());
            pstmt.setLong(6, bug.getAssigneeId());
            pstmt.setInt(7, bug.getReopenCount());
            pstmt.setTimestamp(8, Timestamp.valueOf(bug.getUpdatedAt()));
            if (bug.getDueDate() != null) {
                pstmt.setTimestamp(9, Timestamp.valueOf(bug.getDueDate()));
            } else {
                pstmt.setNull(9, Types.TIMESTAMP);
            }
            pstmt.setLong(10, bug.getId());
            
            int rowsUpdated = pstmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    // DELETE
    public boolean deleteBug(long id) throws SQLException {
        String sql = "DELETE FROM bug WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            int rowsDeleted = pstmt.executeUpdate();
            return rowsDeleted > 0;
        }
    }

    // Helper method to map ResultSet to Bug object
    private Bug mapResultSetToBug(ResultSet rs) throws SQLException {
        Bug bug = new Bug();
        bug.setId(rs.getLong("id"));
        bug.setTitle(rs.getString("title"));
        bug.setDescription(rs.getString("description"));
        bug.setStatus(rs.getString("status"));
        bug.setSeverity(rs.getString("severity"));
        bug.setPriority(rs.getString("priority"));
        bug.setReporterId(rs.getLong("reporter_id"));
        bug.setAssigneeId(rs.getLong("assignee_id"));
        bug.setModuleId(rs.getLong("module_id"));
        bug.setCoreModule(rs.getBoolean("core_module"));
        bug.setReopenCount(rs.getInt("reopen_count"));
        
        Timestamp createdAtTs = rs.getTimestamp("created_at");
        if (createdAtTs != null) {
            bug.setCreatedAt(createdAtTs.toLocalDateTime());
        }
        
        Timestamp updatedAtTs = rs.getTimestamp("updated_at");
        if (updatedAtTs != null) {
            bug.setUpdatedAt(updatedAtTs.toLocalDateTime());
        }
        
        Timestamp dueDateTs = rs.getTimestamp("due_date");
        if (dueDateTs != null) {
            bug.setDueDate(dueDateTs.toLocalDateTime());
        }
        
        return bug;
    }
}
