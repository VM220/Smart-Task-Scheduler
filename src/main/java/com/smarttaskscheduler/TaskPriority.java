package com.smarttaskscheduler;

public enum TaskPriority {
    LOW, MEDIUM, HIGH, CRITICAL;

    @Override
    public String toString() {
        switch (this) {
            case CRITICAL: return "Critical";
            case HIGH: return "High";
            case MEDIUM: return "Medium";
            default: return "Low";
        }
    }
}
