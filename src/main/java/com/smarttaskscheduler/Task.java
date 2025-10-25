package com.smarttaskscheduler;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Task implements Comparable<Task> {
    private String id;
    private String title;
    private String details;
    private TaskPriority priority;
    private LocalDateTime deadline;
    private boolean completed;

    public Task() {
        this.id = UUID.randomUUID().toString();
    }

    public Task(String title, String details, TaskPriority priority, LocalDateTime deadline) {
        this();
        this.title = title;
        this.details = details;
        this.priority = priority;
        this.deadline = deadline;
        this.completed = false;
    }

    // getters & setters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public TaskPriority getPriority() { return priority; }
    public void setPriority(TaskPriority priority) { this.priority = priority; }
    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    @Override
    public int compareTo(Task other) {
        // Higher priority first (CRITICAL > HIGH > MEDIUM > LOW)
        int pr = other.priority.ordinal() - this.priority.ordinal();
        if (pr != 0) return pr;

        if (this.deadline == null && other.deadline == null) return 0;
        if (this.deadline == null) return 1; // other earlier
        if (other.deadline == null) return -1;
        return this.deadline.compareTo(other.deadline);
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        String dl = deadline == null ? "No deadline" : deadline.format(fmt);
        return String.format("%s [%s] — %s", title, priority, dl);
    }
}
