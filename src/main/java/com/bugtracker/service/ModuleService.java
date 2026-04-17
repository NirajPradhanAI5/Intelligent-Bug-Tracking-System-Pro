package com.bugtracker.service;

import com.bugtracker.dao.ModuleDAO;
import com.bugtracker.model.Module;
import java.sql.SQLException;
import java.util.List;

public class ModuleService {
    private ModuleDAO moduleDAO = new ModuleDAO();

    /**
     * Create new module with validation
     */
    public boolean createModule(Module module) throws Exception {
        // Validate required fields
        if (module.getName() == null || module.getName().isEmpty()) {
            throw new IllegalArgumentException("Module name is required");
        }
        
        // Check unique constraint
        if (moduleDAO.moduleNameExists(module.getName())) {
            throw new IllegalArgumentException("Module name already exists");
        }
        
        try {
            return moduleDAO.createModule(module);
        } catch (SQLException e) {
            throw new Exception("Error creating module", e);
        }
    }

    /**
     * Get module by ID
     */
    public Module getModuleById(long id) throws Exception {
        try {
            return moduleDAO.getModuleById(id);
        } catch (SQLException e) {
            throw new Exception("Error retrieving module", e);
        }
    }

    /**
     * Get module by name
     */
    public Module getModuleByName(String name) throws Exception {
        try {
            return moduleDAO.getModuleByName(name);
        } catch (SQLException e) {
            throw new Exception("Error retrieving module", e);
        }
    }

    /**
     * Get all modules
     */
    public List<Module> getAllModules() throws Exception {
        try {
            return moduleDAO.getAllModules();
        } catch (SQLException e) {
            throw new Exception("Error retrieving modules", e);
        }
    }

    /**
     * Update module
     */
    public boolean updateModule(Module module) throws Exception {
        if (module.getId() <= 0) {
            throw new IllegalArgumentException("Module ID is required");
        }
        
        try {
            Module existing = moduleDAO.getModuleById(module.getId());
            if (existing == null) {
                throw new IllegalArgumentException("Module not found");
            }
            
            return moduleDAO.updateModule(module);
        } catch (SQLException e) {
            throw new Exception("Error updating module", e);
        }
    }

    /**
     * Delete module
     */
    public boolean deleteModule(long moduleId) throws Exception {
        try {
            Module module = moduleDAO.getModuleById(moduleId);
            if (module == null) {
                throw new IllegalArgumentException("Module not found");
            }
            
            return moduleDAO.deleteModule(moduleId);
        } catch (SQLException e) {
            throw new Exception("Error deleting module", e);
        }
    }
}
