package com.library.model;

public enum PatronType {

    FACULTY(1, "Faculty"),

    RESEARCH_SCHOLAR(2, "Research Scholar"),

    STUDENT(3, "Student"),

    GUEST(4, "Guest");

    private final int priorityLevel;
    private final String displayName;

    PatronType(int priorityLevel, String displayName) {
        this.priorityLevel = priorityLevel;
        this.displayName = displayName;
    }

    public int getPriorityLevel() {
        return priorityLevel;
    }

    public String getDisplayName() {
        return displayName;
    }
}
