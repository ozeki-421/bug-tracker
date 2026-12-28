package com.example.bugtracker;

public enum BugType {
    QA("QA"),
    DEFECT("障害"),
    SPEC_CHECK("仕様確認");

    private final String displayName;

    BugType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
