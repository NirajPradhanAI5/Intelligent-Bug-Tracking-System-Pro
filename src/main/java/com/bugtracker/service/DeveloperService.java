package com.bugtracker.service;

import com.bugtracker.dao.DeveloperDAO;
import com.bugtracker.model.Developer;
import com.bugtracker.util.AES256Encryption;
import java.sql.SQLException;
import java.util.List;

public class DeveloperService {
    private DeveloperDAO developerDAO = new DeveloperDAO();

    /**
     * Create new developer with validation
     */
    public boolean createDeveloper(Developer developer) throws Exception {
        // Validate required fields
        if (developer.getUsername() == null || developer.getUsername().isEmpty()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (developer.getEmail() == null || developer.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (developer.getFullName() == null || developer.getFullName().isEmpty()) {
            throw new IllegalArgumentException("Full name is required");
        }
        
        // Check unique constraints
        if (developerDAO.usernameExists(developer.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (developerDAO.emailExists(developer.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        // Encrypt password before storing
        String plainPassword = developer.getPasswordHash(); // This contains the plain password initially
        String encryptedPassword = AES256Encryption.encrypt(plainPassword);
        developer.setPasswordHash(encryptedPassword);
        
        try {
            return developerDAO.createDeveloper(developer);
        } catch (SQLException e) {
            throw new Exception("Error creating developer", e);
        }
    }

    /**
     * Get developer by ID
     */
    public Developer getDeveloperById(long id) throws Exception {
        try {
            return developerDAO.getDeveloperById(id);
        } catch (SQLException e) {
            throw new Exception("Error retrieving developer", e);
        }
    }

    /**
     * Get all developers
     */
    public List<Developer> getAllDevelopers() throws Exception {
        try {
            return developerDAO.getAllDevelopers();
        } catch (SQLException e) {
            throw new Exception("Error retrieving developers", e);
        }
    }

    /**
     * Update developer profile (not password)
     */
    public boolean updateDeveloper(Developer developer) throws Exception {
        if (developer.getId() <= 0) {
            throw new IllegalArgumentException("Developer ID is required");
        }
        
        try {
            Developer existing = developerDAO.getDeveloperById(developer.getId());
            if (existing == null) {
                throw new IllegalArgumentException("Developer not found");
            }
            
            return developerDAO.updateDeveloper(developer);
        } catch (SQLException e) {
            throw new Exception("Error updating developer", e);
        }
    }

    /**
     * Update developer password
     */
    public boolean updateDeveloperPassword(long developerId, String newPassword) throws Exception {
        if (newPassword == null || newPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        
        try {
            Developer developer = developerDAO.getDeveloperById(developerId);
            if (developer == null) {
                throw new IllegalArgumentException("Developer not found");
            }
            
            String encryptedPassword = AES256Encryption.encrypt(newPassword);
            return developerDAO.updatePassword(developerId, encryptedPassword);
        } catch (SQLException e) {
            throw new Exception("Error updating password", e);
        }
    }

    /**
     * Delete developer
     */
    public boolean deleteDeveloper(long developerId) throws Exception {
        try {
            Developer developer = developerDAO.getDeveloperById(developerId);
            if (developer == null) {
                throw new IllegalArgumentException("Developer not found");
            }
            
            return developerDAO.deleteDeveloper(developerId);
        } catch (SQLException e) {
            throw new Exception("Error deleting developer", e);
        }
    }

    /**
     * Toggle developer active status
     */
    public boolean toggleDeveloperActive(long developerId) throws Exception {
        try {
            Developer developer = developerDAO.getDeveloperById(developerId);
            if (developer == null) {
                throw new IllegalArgumentException("Developer not found");
            }
            
            developer.setActive(!developer.isActive());
            return developerDAO.updateDeveloper(developer);
        } catch (SQLException e) {
            throw new Exception("Error updating developer status", e);
        }
    }

    /**
     * Toggle developer locked status
     */
    public boolean toggleDeveloperLocked(long developerId) throws Exception {
        try {
            Developer developer = developerDAO.getDeveloperById(developerId);
            if (developer == null) {
                throw new IllegalArgumentException("Developer not found");
            }
            
            developer.setLocked(!developer.isLocked());
            return developerDAO.updateDeveloper(developer);
        } catch (SQLException e) {
            throw new Exception("Error updating developer lock status", e);
        }
    }

    /**
     * Validate developer is active and not locked
     */
    public boolean isValidForAssignment(long developerId) throws Exception {
        try {
            Developer developer = developerDAO.getDeveloperById(developerId);
            if (developer == null) {
                return false;
            }
            
            return developer.isActive() && !developer.isLocked();
        } catch (SQLException e) {
            throw new Exception("Error validating developer", e);
        }
    }
}
