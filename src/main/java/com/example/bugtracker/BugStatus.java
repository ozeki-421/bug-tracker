package com.example.bugtracker;

public enum BugStatus {
    NEW("新規"),
    FIXING("修正中"),
    FIXED("修正完了"),
    VERIFIED("確認完了"),
    ON_HOLD("保留"),
    CLOSED("クローズ");

    private final String displayName;

    BugStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
