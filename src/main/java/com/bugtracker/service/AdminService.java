package com.bugtracker.service;

import com.bugtracker.dao.AdminDAO;
import com.bugtracker.dao.AdminDeveloperDAO;
import com.bugtracker.model.Admin;
import com.bugtracker.util.AES256Encryption;
import java.sql.SQLException;
import java.util.List;

public class AdminService {
    private AdminDAO adminDAO = new AdminDAO();
    private AdminDeveloperDAO adminDeveloperDAO = new AdminDeveloperDAO();

    /**
     * Create new admin with validation
     */
    public boolean createAdmin(Admin admin) throws Exception {
        // Validate required fields
        if (admin.getUsername() == null || admin.getUsername().isEmpty()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (admin.getEmail() == null || admin.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (admin.getFullName() == null || admin.getFullName().isEmpty()) {
            throw new IllegalArgumentException("Full name is required");
        }
        
        // Check unique constraints
        if (adminDAO.usernameExists(admin.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (adminDAO.emailExists(admin.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        // Encrypt password before storing
        String plainPassword = admin.getPasswordHash(); // This contains the plain password initially
        String encryptedPassword = AES256Encryption.encrypt(plainPassword);
        admin.setPasswordHash(encryptedPassword);
        
        try {
            return adminDAO.createAdmin(admin);
        } catch (SQLException e) {
            throw new Exception("Error creating admin", e);
        }
    }

    /**
     * Get admin by ID
     */
    public Admin getAdminById(long id) throws Exception {
        try {
            return adminDAO.getAdminById(id);
        } catch (SQLException e) {
            throw new Exception("Error retrieving admin", e);
        }
    }

    /**
     * Get all admins
     */
    public List<Admin> getAllAdmins() throws Exception {
        try {
            return adminDAO.getAllAdmins();
        } catch (SQLException e) {
            throw new Exception("Error retrieving admins", e);
        }
    }

    /**
     * Update admin profile (not password)
     */
    public boolean updateAdmin(Admin admin) throws Exception {
        if (admin.getId() <= 0) {
            throw new IllegalArgumentException("Admin ID is required");
        }
        
        try {
            Admin existing = adminDAO.getAdminById(admin.getId());
            if (existing == null) {
                throw new IllegalArgumentException("Admin not found");
            }
            
            return adminDAO.updateAdmin(admin);
        } catch (SQLException e) {
            throw new Exception("Error updating admin", e);
        }
    }

    /**
     * Update admin password
     */
    public boolean updateAdminPassword(long adminId, String newPassword) throws Exception {
        if (newPassword == null || newPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        
        try {
            Admin admin = adminDAO.getAdminById(adminId);
            if (admin == null) {
                throw new IllegalArgumentException("Admin not found");
            }
            
            String encryptedPassword = AES256Encryption.encrypt(newPassword);
            return adminDAO.updatePassword(adminId, encryptedPassword);
        } catch (SQLException e) {
            throw new Exception("Error updating password", e);
        }
    }

    /**
     * Delete admin and remove all developer mappings
     */
    public boolean deleteAdmin(long adminId) throws Exception {
        try {
            Admin admin = adminDAO.getAdminById(adminId);
            if (admin == null) {
                throw new IllegalArgumentException("Admin not found");
            }
            
            // Remove all developer mappings
            adminDeveloperDAO.removeAllDevelopersFromAdmin(adminId);
            
            // Delete admin
            return adminDAO.deleteAdmin(adminId);
        } catch (SQLException e) {
            throw new Exception("Error deleting admin", e);
        }
    }

    /**
     * Toggle admin active status
     */
    public boolean toggleAdminActive(long adminId) throws Exception {
        try {
            Admin admin = adminDAO.getAdminById(adminId);
            if (admin == null) {
                throw new IllegalArgumentException("Admin not found");
            }
            
            admin.setActive(!admin.isActive());
            return adminDAO.updateAdmin(admin);
        } catch (SQLException e) {
            throw new Exception("Error updating admin status", e);
        }
    }

    /**
     * Toggle admin locked status
     */
    public boolean toggleAdminLocked(long adminId) throws Exception {
        try {
            Admin admin = adminDAO.getAdminById(adminId);
            if (admin == null) {
                throw new IllegalArgumentException("Admin not found");
            }
            
            admin.setLocked(!admin.isLocked());
            return adminDAO.updateAdmin(admin);
        } catch (SQLException e) {
            throw new Exception("Error updating admin lock status", e);
        }
    }
}
