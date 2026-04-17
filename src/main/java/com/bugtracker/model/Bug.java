package com.bugtracker.model;

import java.time.LocalDateTime;

public class Bug {
    private long id;
    private String title;
    private String description;
    private String status;
    private String severity;
    private String priority;
    private long reporterId;
    private long assigneeId;
    private long moduleId;
    private boolean coreModule;
    private int reopenCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime dueDate;

    public Bug() {}

    public Bug(String title, String description, long reporterId, long moduleId) {
        this.title = title;
        this.description = description;
        this.reporterId = reporterId;
        this.moduleId = moduleId;
        this.status = "OPEN";
        this.severity = "MEDIUM";
        this.priority = "MEDIUM";
        this.coreModule = false;
        this.reopenCount = 0;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public long getReporterId() { return reporterId; }
    public void setReporterId(long reporterId) { this.reporterId = reporterId; }

    public long getAssigneeId() { return assigneeId; }
    public void setAssigneeId(long assigneeId) { this.assigneeId = assigneeId; }

    public long getModuleId() { return moduleId; }
    public void setModuleId(long moduleId) { this.moduleId = moduleId; }

    public boolean isCoreModule() { return coreModule; }
    public void setCoreModule(boolean coreModule) { this.coreModule = coreModule; }

    public int getReopenCount() { return reopenCount; }
    public void setReopenCount(int reopenCount) { this.reopenCount = reopenCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
}
