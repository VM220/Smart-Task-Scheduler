package com.smarttaskscheduler;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class TaskManager {
    // PriorityQueue manages order by Task.compareTo
    private PriorityQueue<Task> queue;
    // Also keep a map for quick lookup and an ordered list for UI
    private Map<String, Task> tasks;

    public TaskManager() {
        queue = new PriorityQueue<>();
        tasks = new HashMap<>();
    }

    public synchronized void addTask(Task t) {
        tasks.put(t.getId(), t);
        queue.remove(t); // ensure no duplicates
        queue.offer(t);
    }

    public synchronized void updateTask(Task t) {
        tasks.put(t.getId(), t);
        // rebuild queue safely
        rebuildQueue();
    }

    public synchronized void removeTask(String id) {
        Task t = tasks.remove(id);
        if (t != null) queue.remove(t);
    }

    public synchronized List<Task> getAllTasksSorted() {
        // return as list ordered by priority+deadline
        return queue.stream()
                .sorted()
                .collect(Collectors.toList());
    }

    public synchronized Optional<Task> getById(String id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public synchronized List<Task> getTodayTasks() {
        LocalDate today = LocalDate.now();
        return tasks.values().stream()
                .filter(t -> t.getDeadline() != null &&
                        t.getDeadline().toLocalDate().equals(today))
                .sorted()
                .collect(Collectors.toList());
    }

    public synchronized List<Task> getHighPriorityTasks() {
        return tasks.values().stream()
                .filter(t -> t.getPriority() == TaskPriority.HIGH || t.getPriority() == TaskPriority.CRITICAL)
                .sorted()
                .collect(Collectors.toList());
    }

    public synchronized void setAll(Collection<Task> all) {
        tasks.clear();
        for (Task t : all) tasks.put(t.getId(), t);
        rebuildQueue();
    }

    private void rebuildQueue() {
        queue.clear();
        queue.addAll(tasks.values());
    }
}
