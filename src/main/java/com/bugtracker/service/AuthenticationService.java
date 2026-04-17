package com.bugtracker.service;

import com.bugtracker.dao.AdminDAO;
import com.bugtracker.dao.DeveloperDAO;
import com.bugtracker.model.Admin;
import com.bugtracker.model.Developer;
import com.bugtracker.util.AES256Encryption;
import java.sql.SQLException;

public class AuthenticationService {
    private AdminDAO adminDAO = new AdminDAO();
    private DeveloperDAO developerDAO = new DeveloperDAO();

    /**
     * Login for Admin
     * @param username Admin username
     * @param plainPassword Plain password entered by user
     * @return Admin object if successful, null if failed
     */
    public Admin loginAdmin(String username, String plainPassword) throws Exception {
        try {
            Admin admin = adminDAO.getAdminByUsername(username);
            
            if (admin == null) {
                return null; // User not found
            }
            
            // Check if admin is active and not locked
            if (!admin.isActive() || admin.isLocked()) {
                return null;
            }
            
            // Encrypt incoming password and compare with stored hash
            String encryptedPassword = AES256Encryption.encrypt(plainPassword);
            
            if (!encryptedPassword.equals(admin.getPasswordHash())) {
                return null; // Password mismatch
            }
            
            // Update last login timestamp
            adminDAO.updateLastLogin(admin.getId());
            
            return admin;
            
        } catch (SQLException e) {
            throw new Exception("Database error during admin login", e);
        }
    }

    /**
     * Login for Developer
     * @param username Developer username
     * @param plainPassword Plain password entered by user
     * @return Developer object if successful, null if failed
     */
    public Developer loginDeveloper(String username, String plainPassword) throws Exception {
        try {
            Developer developer = developerDAO.getDeveloperByUsername(username);
            
            if (developer == null) {
                return null; // User not found
            }
            
            // Check if developer is active and not locked
            if (!developer.isActive() || developer.isLocked()) {
                return null;
            }
            
            // Encrypt incoming password and compare with stored hash
            String encryptedPassword = AES256Encryption.encrypt(plainPassword);
            
            if (!encryptedPassword.equals(developer.getPasswordHash())) {
                return null; // Password mismatch
            }
            
            // Update last login timestamp
            developerDAO.updateLastLogin(developer.getId());
            
            return developer;
            
        } catch (SQLException e) {
            throw new Exception("Database error during developer login", e);
        }
    }

    /**
     * Validate credentials and return user type
     * @param username Username
     * @param plainPassword Password
     * @return "ADMIN", "DEVELOPER", or null
     */
    public String validateAndGetUserType(String username, String plainPassword) throws Exception {
        try {
            Admin admin = loginAdmin(username, plainPassword);
            if (admin != null) {
                return "ADMIN";
            }
            
            Developer developer = loginDeveloper(username, plainPassword);
            if (developer != null) {
                return "DEVELOPER";
            }
            
            return null;
        } catch (Exception e) {
            throw e;
        }
    }
}
