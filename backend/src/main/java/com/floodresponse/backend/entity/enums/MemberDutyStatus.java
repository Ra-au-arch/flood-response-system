package com.floodresponse.backend.entity.enums;

public enum MemberDutyStatus {
    PRESENT("Present & Ready"),
    ON_DUTY("On Active Mission"),
    ABSENT("Absent / Off Duty"),
    STANDBY("On Standby");

    private final String displayName;

    MemberDutyStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
