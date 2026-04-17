package com.bugtracker.model;

import java.time.LocalDateTime;

public class Module {
    private long id;
    private String name;
    private String description;
    private String owner;
    private boolean coreModule;
    private String criticalityLevel;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Module() {}

    public Module(String name, String description, String owner) {
        this.name = name;
        this.description = description;
        this.owner = owner;
        this.coreModule = false;
        this.criticalityLevel = "LOW";
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }

    public boolean isCoreModule() { return coreModule; }
    public void setCoreModule(boolean coreModule) { this.coreModule = coreModule; }

    public String getCriticalityLevel() { return criticalityLevel; }
    public void setCriticalityLevel(String criticalityLevel) { this.criticalityLevel = criticalityLevel; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
