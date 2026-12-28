package com.example.bugtracker;

public enum Severity {
    HIGH("高"),
    MEDIUM("中"),
    LOW("低");

    private final String displayName;

    Severity(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
