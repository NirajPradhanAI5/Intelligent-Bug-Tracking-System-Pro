package com.bugtracker.service;

import com.bugtracker.dao.BugDAO;
import com.bugtracker.dao.ModuleDAO;
import com.bugtracker.dao.DeveloperDAO;
import com.bugtracker.model.Bug;
import com.bugtracker.model.Module;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class BugService {
    private BugDAO bugDAO = new BugDAO();
    private ModuleDAO moduleDAO = new ModuleDAO();
    private DeveloperDAO developerDAO = new DeveloperDAO();

    // Severity levels
    private static final String[] SEVERITY_LEVELS = {"LOW", "MEDIUM", "HIGH", "CRITICAL"};

    /**
     * Create bug with severity rules applied
     */
    public long createBug(Bug bug) throws Exception {
        // Validate required fields
        if (bug.getTitle() == null || bug.getTitle().isEmpty()) {
            throw new IllegalArgumentException("Bug title is required");
        }
        if (bug.getReporterId() <= 0) {
            throw new IllegalArgumentException("Reporter ID is required");
        }
        if (bug.getModuleId() <= 0) {
            throw new IllegalArgumentException("Module ID is required");
        }
        
        try {
            // Get module to check if it's core
            Module module = moduleDAO.getModuleById(bug.getModuleId());
            if (module == null) {
                throw new IllegalArgumentException("Module not found");
            }
            
            // Set core_module flag based on module's core_module status
            bug.setCoreModule(module.isCoreModule());
            
            // Apply severity escalation rules
            bug = applySeverityRules(bug, module);
            
            // Map severity to priority
            bug.setPriority(mapSeverityToPriority(bug.getSeverity()));
            
            // Create bug and return ID
            return bugDAO.createBug(bug);
        } catch (SQLException e) {
            throw new Exception("Error creating bug", e);
        }
    }

    /**
     * Get bug by ID
     */
    public Bug getBugById(long id) throws Exception {
        try {
            return bugDAO.getBugById(id);
        } catch (SQLException e) {
            throw new Exception("Error retrieving bug", e);
        }
    }

    /**
     * Get all bugs (returned in order by ID for DSA operations)
     */
    public List<Bug> getAllBugs() throws Exception {
        try {
            return bugDAO.getAllBugs();
        } catch (SQLException e) {
            throw new Exception("Error retrieving bugs", e);
        }
    }

    /**
     * Get bugs by status
     */
    public List<Bug> getBugsByStatus(String status) throws Exception {
        try {
            return bugDAO.getBugsByStatus(status);
        } catch (SQLException e) {
            throw new Exception("Error retrieving bugs", e);
        }
    }

    /**
     * Get bugs by severity
     */
    public List<Bug> getBugsBySeverity(String severity) throws Exception {
        try {
            return bugDAO.getBugsBySeverity(severity);
        } catch (SQLException e) {
            throw new Exception("Error retrieving bugs", e);
        }
    }

    /**
     * Get bugs by assignee
     */
    public List<Bug> getBugsByAssignee(long assigneeId) throws Exception {
        try {
            return bugDAO.getBugsByAssignee(assigneeId);
        } catch (SQLException e) {
            throw new Exception("Error retrieving bugs", e);
        }
    }

    /**
     * Get bugs by module
     */
    public List<Bug> getBugsByModule(long moduleId) throws Exception {
        try {
            return bugDAO.getBugsByModule(moduleId);
        } catch (SQLException e) {
            throw new Exception("Error retrieving bugs", e);
        }
    }

    /**
     * Update bug with severity rules
     */
    public boolean updateBug(Bug bug) throws Exception {
        if (bug.getId() <= 0) {
            throw new IllegalArgumentException("Bug ID is required");
        }
        
        try {
            Bug existing = bugDAO.getBugById(bug.getId());
            if (existing == null) {
                throw new IllegalArgumentException("Bug not found");
            }
            
            // Check if status changed from CLOSED to OPEN
            if ("CLOSED".equals(existing.getStatus()) && "OPEN".equals(bug.getStatus())) {
                bug.setReopenCount(existing.getReopenCount() + 1);
            } else {
                bug.setReopenCount(existing.getReopenCount());
            }
            
            // Get module for severity rules
            Module module = moduleDAO.getModuleById(bug.getModuleId());
            if (module == null) {
                throw new IllegalArgumentException("Module not found");
            }
            
            // Apply severity escalation rules
            bug = applySeverityRules(bug, module);
            
            // Map severity to priority
            bug.setPriority(mapSeverityToPriority(bug.getSeverity()));
            
            return bugDAO.updateBug(bug);
        } catch (SQLException e) {
            throw new Exception("Error updating bug", e);
        }
    }

    /**
     * Delete bug
     */
    public boolean deleteBug(long bugId) throws Exception {
        try {
            Bug bug = bugDAO.getBugById(bugId);
            if (bug == null) {
                throw new IllegalArgumentException("Bug not found");
            }
            
            return bugDAO.deleteBug(bugId);
        } catch (SQLException e) {
            throw new Exception("Error deleting bug", e);
        }
    }

    /**
     * ====== DSA: BINARY SEARCH ======
     * Find bug by ID using binary search
     * Assumes bugs list is sorted by ID
     */
    public Bug searchBugById(List<Bug> bugs, long targetId) {
        int left = 0;
        int right = bugs.size() - 1;
        
        while (left <= right) {
            int mid = left + (right - left) / 2;
            Bug midBug = bugs.get(mid);
            
            if (midBug.getId() == targetId) {
                return midBug;
            } else if (midBug.getId() < targetId) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        
        return null;
    }

    /**
     * ====== DSA: BUBBLE SORT ======
     * Sort bugs by severity (ascending or descending)
     */
    public List<Bug> sortBugsBySeverity(List<Bug> bugs, boolean ascending) {
        List<Bug> sorted = new ArrayList<>(bugs);
        int n = sorted.size();
        
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                Bug current = sorted.get(j);
                Bug next = sorted.get(j + 1);
                
                int currentSeverityIndex = getSeverityIndex(current.getSeverity());
                int nextSeverityIndex = getSeverityIndex(next.getSeverity());
                
                boolean shouldSwap = ascending ?
                    (currentSeverityIndex > nextSeverityIndex) :
                    (currentSeverityIndex < nextSeverityIndex);
                
                if (shouldSwap) {
                    Bug temp = sorted.get(j);
                    sorted.set(j, sorted.get(j + 1));
                    sorted.set(j + 1, temp);
                }
            }
        }
        
        return sorted;
    }

    /**
     * ====== DSA: BUBBLE SORT ======
     * Sort bugs by ID (ascending or descending)
     */
    public List<Bug> sortBugsById(List<Bug> bugs, boolean ascending) {
        List<Bug> sorted = new ArrayList<>(bugs);
        int n = sorted.size();
        
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                Bug current = sorted.get(j);
                Bug next = sorted.get(j + 1);
                
                boolean shouldSwap = ascending ?
                    (current.getId() > next.getId()) :
                    (current.getId() < next.getId());
                
                if (shouldSwap) {
                    Bug temp = sorted.get(j);
                    sorted.set(j, sorted.get(j + 1));
                    sorted.set(j + 1, temp);
                }
            }
        }
        
        return sorted;
    }

    /**
     * ====== SEVERITY ESCALATION RULE ENGINE ======
     * Apply all severity rules to a bug
     */
    private Bug applySeverityRules(Bug bug, Module module) {
        String originalSeverity = bug.getSeverity();
        
        // Rule 1: Reopen Rule - If reopened 3+ times, escalate
        if (bug.getReopenCount() >= 3) {
            bug.setSeverity(escalateSeverity(bug.getSeverity()));
        }
        
        // Rule 2: Time Rule - If open for more than 7 days, escalate
        if (bug.getCreatedAt() != null) {
            long daysOpen = ChronoUnit.DAYS.between(bug.getCreatedAt(), LocalDateTime.now());
            if (daysOpen > 7) {
                bug.setSeverity(escalateSeverity(bug.getSeverity()));
            }
        }
        
        // Rule 3: Core Module Rule - If core module and LOW, set to MEDIUM
        if (bug.isCoreModule() && "LOW".equals(bug.getSeverity())) {
            bug.setSeverity("MEDIUM");
        }
        
        // Rule 4: Critical Module Rule - If module criticality is CRITICAL, set HIGH or CRITICAL
        if ("CRITICAL".equals(module.getCriticalityLevel())) {
            if ("LOW".equals(bug.getSeverity()) || "MEDIUM".equals(bug.getSeverity())) {
                bug.setSeverity("HIGH");
            }
        }
        
        // Rule 5: Cap Rule - Never exceed CRITICAL
        if (getSeverityIndex(bug.getSeverity()) > getSeverityIndex("CRITICAL")) {
            bug.setSeverity("CRITICAL");
        }
        
        return bug;
    }

    /**
     * Escalate severity to next level
     */
    private String escalateSeverity(String currentSeverity) {
        int currentIndex = getSeverityIndex(currentSeverity);
        if (currentIndex < SEVERITY_LEVELS.length - 1) {
            return SEVERITY_LEVELS[currentIndex + 1];
        }
        return SEVERITY_LEVELS[SEVERITY_LEVELS.length - 1]; // Return CRITICAL if already at max
    }

    /**
     * Get index of severity level
     */
    private int getSeverityIndex(String severity) {
        for (int i = 0; i < SEVERITY_LEVELS.length; i++) {
            if (SEVERITY_LEVELS[i].equals(severity)) {
                return i;
            }
        }
        return 0; // Default to LOW if not found
    }

    /**
     * ====== PRIORITY MAPPING ======
     * Map severity to priority
     */
    private String mapSeverityToPriority(String severity) {
        switch (severity) {
            case "LOW":
                return "LOW";
            case "MEDIUM":
                return "MEDIUM";
            case "HIGH":
                return "HIGH";
            case "CRITICAL":
                return "URGENT";
            default:
                return "MEDIUM";
        }
    }
}
