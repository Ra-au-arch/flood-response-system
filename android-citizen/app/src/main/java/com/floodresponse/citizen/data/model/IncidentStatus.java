package com.floodresponse.citizen.data.model;

public enum IncidentStatus {
    PENDING("Pending Verification"),
    ASSIGNED("Rescue Team Assigned"),
    IN_PROGRESS("Operation In Progress"),
    RESOLVED("Mission Completed"),
    COMPLETED("Mission Completed");

    private final String displayName;

    IncidentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
